package com.seleniumide.reporting.chart;

import com.seleniumide.runner.TestExecutionReport;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.general.DefaultPieDataset;

import java.awt.Color;
import java.awt.Font;
import java.awt.image.BufferedImage;

public class ChartGenerator {

    public static BufferedImage createSummaryPieChart(TestExecutionReport report, int width, int height) {
        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        dataset.setValue("Passed", report.getTestsPassed());
        dataset.setValue("Failed", report.getTestsFailed());
        dataset.setValue("Skipped", report.getTotalTests() - report.getTestsPassed() - report.getTestsFailed());

        JFreeChart pieChart = ChartFactory.createPieChart(
                "Test Execution Summary",
                dataset,
                true,
                true,
                false
        );

        @SuppressWarnings("unchecked")
        PiePlot<String> plot = (PiePlot<String>) pieChart.getPlot();
        plot.setSectionPaint("Passed", new Color(0, 176, 80)); // Green
        plot.setSectionPaint("Failed", new Color(255, 0, 0));   // Red
        plot.setSectionPaint("Skipped", new Color(255, 192, 0)); // Orange
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setLabelFont(new Font("SansSerif", Font.PLAIN, 12));
        plot.setNoDataMessage("No data available");
        plot.setCircular(true);
        plot.setLabelGap(0.02);

        pieChart.setBackgroundPaint(Color.WHITE);
        pieChart.getTitle().setFont(new Font("SansSerif", Font.BOLD, 18));

        return pieChart.createBufferedImage(width, height);
    }
}