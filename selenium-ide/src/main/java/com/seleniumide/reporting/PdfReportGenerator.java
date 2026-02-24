package com.seleniumide.reporting;

import com.seleniumide.runner.TestCaseResult;
import com.seleniumide.runner.TestExecutionReport;
import com.seleniumide.reporting.chart.ChartGenerator;
import com.seleniumide.runner.TestStepResult;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;

public class PdfReportGenerator {

    private static final Logger logger = LoggerFactory.getLogger(PdfReportGenerator.class);
    private PDDocument document;
    private PDPageContentStream contentStream;
    private float yPosition;
    private final float startX = 50;
    private final float startY = 750;
    private final float pageBottomMargin = 50;
    private final float pageWidth = PDRectangle.A4.getWidth();

    public void generate(File outputFile, TestExecutionReport report) {
        try (PDDocument doc = new PDDocument()) {
            this.document = doc;

            drawSummaryChartPage(report);

            addNewPage();
            drawSummaryDashboard(report);

            for (TestCaseResult tcResult : report.getTestCaseResults()) {
                drawTestCaseResult(tcResult);
            }

            contentStream.close();
            document.save(outputFile);
            logger.info("PDF report generated successfully at: {}", outputFile.getAbsolutePath());

        } catch (IOException e) {
            logger.error("Failed to generate PDF report", e);
        }
    }

    private void addNewPage() throws IOException {
        if (contentStream != null) {
            contentStream.close();
        }
        PDPage page = new PDPage(PDRectangle.A4);
        document.addPage(page);
        contentStream = new PDPageContentStream(document, page);
        yPosition = startY;
    }

    private void drawSummaryDashboard(TestExecutionReport report) throws IOException {
        contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 18);
        drawText("Test Execution Summary", startX, yPosition);
        yPosition -= 30;

        String summary = String.format("Total Tests: %d | Passed: %d | Failed: %d | Duration: %.2fs",
                report.getTotalTests(), report.getTestsPassed(), report.getTestsFailed(), report.getTotalDuration() / 1000.0);

        contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
        drawText(summary, startX, yPosition);
        yPosition -= 40;
    }

    private void drawSummaryChartPage(TestExecutionReport report) throws IOException {
        addNewPage();
        contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 24);
        drawText("Test Execution Report", startX, startY);
        yPosition -= 50;
        
        BufferedImage chartImage = ChartGenerator.createSummaryPieChart(report, 500, 400);
        PDImageXObject pdImage = LosslessFactory.createFromImage(document, chartImage);

        contentStream.drawImage(pdImage, startX, yPosition - 350, 500, 400);
    }

    private void drawTestCaseResult(TestCaseResult tcResult) throws IOException {
        if (yPosition < 200) { // Check if space is enough for header and some rows
            addNewPage();
        }
        
        contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 14);
        Color titleColor = tcResult.getStatus() == com.seleniumide.runner.StepStatus.PASS ? new Color(20, 120, 20) : Color.RED;
        contentStream.setNonStrokingColor(titleColor);
        drawText(String.format("Test Case: %s [%s]", tcResult.getTestCaseName(), tcResult.getStatus()), startX, yPosition);
        contentStream.setNonStrokingColor(Color.BLACK); // Reset color
        yPosition -= 25;

        String[][] tableData = new String[tcResult.getStepResults().size() + 1][4];
        tableData[0] = new String[]{"Step Description", "Status", "Duration (ms)", "Details"};

        int i = 1;
        for (TestStepResult step : tcResult.getStepResults()) {
            tableData[i++] = new String[]{
                    step.getDescription(),
                    step.getStatus().toString(),
                    String.valueOf(step.getDuration()),
                    step.getErrorMessage() != null ? step.getErrorMessage() : ""
            };
        }

        drawTable(tableData, new float[]{200, 70, 100, 150});

        // Embed screenshot if available for any failed step
        for (TestStepResult step : tcResult.getStepResults()) {
             if (step.getStatus() == com.seleniumide.runner.StepStatus.FAIL && step.getScreenshotPath() != null) {
                if (yPosition < 200) { // Check space for image
                    addNewPage();
                }
                yPosition -= 10;
                drawText("Failure Screenshot:", startX, yPosition);
                yPosition -= 160;
                drawImage(step.getScreenshotPath(), startX, yPosition, 200, 150);
                yPosition -= 10;
                break; // Show first screenshot only for now
            }
        }
    }

    private void drawTable(String[][] data, float[] colWidths) throws IOException {
        final int rows = data.length;
        final int cols = data[0].length;
        final float rowHeight = 20f;
        float tableWidth = 0;
        for (float w : colWidths) {
            tableWidth += w;
        }

        // Draw header
        contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 10);
        drawRow(data[0], colWidths, startX, yPosition, rowHeight);
        yPosition -= rowHeight;

        // Draw rows
        contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 9);
        for (int i = 1; i < rows; i++) {
            if (yPosition < pageBottomMargin + rowHeight) {
                addNewPage();
            }
            drawRow(data[i], colWidths, startX, yPosition, rowHeight);
            yPosition -= rowHeight;
        }
        yPosition -= 20; // Margin after table
    }

    private void drawRow(String[] rowData, float[] colWidths, float x, float y, float rowHeight) throws IOException {
        float currentX = x;
        for (int i = 0; i < rowData.length; i++) {
            Color cellColor = Color.WHITE;
            if (i == 1) { // Status column
                if ("FAIL".equals(rowData[i])) cellColor = new Color(255, 220, 220);
                if ("PASS".equals(rowData[i])) cellColor = new Color(220, 255, 220);
            }
            drawCell(rowData[i], currentX, y, colWidths[i], rowHeight, cellColor);
            currentX += colWidths[i];
        }
    }

    private void drawCell(String text, float x, float y, float width, float height, Color bgColor) throws IOException {
        contentStream.setNonStrokingColor(bgColor);
        contentStream.addRect(x, y, width, height);
        contentStream.fill();

        contentStream.setNonStrokingColor(Color.BLACK);
        contentStream.beginText();
        contentStream.newLineAtOffset(x + 5, y + height / 2 - 3);
        // Simple text wrapping (basic)
        if (text.length() > (width / 4)) {
            text = text.substring(0, (int)(width/4) - 3) + "...";
        }
        contentStream.showText(text != null ? text : "");
        contentStream.endText();
    }
    
    private void drawText(String text, float x, float y) throws IOException {
        contentStream.beginText();
        contentStream.newLineAtOffset(x, y);
        contentStream.showText(text);
        contentStream.endText();
    }
    
    private void drawImage(String imagePath, float x, float y, float width, float height) throws IOException {
        try {
            PDImageXObject pdImage = PDImageXObject.createFromFile(imagePath, document);
            contentStream.drawImage(pdImage, x, y, width, height);
        } catch (Exception e) {
            logger.error("Failed to load or draw image: {}", imagePath, e);
            drawCell("Image not found: " + new File(imagePath).getName(), x, y, width, height, Color.LIGHT_GRAY);
        }
    }
}