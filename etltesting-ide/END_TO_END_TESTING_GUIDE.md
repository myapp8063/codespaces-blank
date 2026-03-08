# End-to-End Testing Guide for the ETL Testing IDE

This document provides a step-by-step guide for testing the core end-to-end functionality of the ETL Testing IDE. We will simulate a simple ETL process where customer data from a source system is transformed and loaded into a target user table.

We will test two scenarios:
1.  A "happy path" where the data has been transformed correctly.
2.  A "failure" scenario where there are errors in the transformed data.

---

## Section 1: Setup - Creating Sample Data Files

For this guide, we will use simple CSV files to act as our "database" tables. Create the following three files on your local machine in a folder you can easily access (e.g., `C:\etl_test_data`).

### 1. Source Data: `source_customers.csv`
This file represents the raw data from the source system.

```csv
id,first_name,last_name,email,registration_date
1,John,Doe,john.doe@email.com,2025-01-15
2,Jane,Smith,jane.smith@email.com,2025-02-20
3,Peter,Jones,peter.jones@email.com,2025-03-10
```

### 2. Correct Target Data: `target_users_good.csv`
This file represents the data after a **correct** ETL transformation.

**Transformation Rules Applied:**
*   `user_id` is mapped from `id`.
*   `full_name` is created by concatenating `first_name` and `last_name`.
*   `email_address` is mapped from `email`.

```csv
user_id,full_name,email_address
1,John Doe,john.doe@email.com
2,Jane Smith,jane.smith@email.com
3,Peter Jones,peter.jones@email.com
```

### 3. Incorrect Target Data: `target_users_bad.csv`
This file represents the data after a **faulty** ETL transformation. Notice the errors for user ID 2 and 3.

**Errors:**
*   The `full_name` for user_id `2` is incorrect (`Jane Doe` instead of `Jane Smith`).
*   The `email_address` for user_id `3` is missing/null.

```csv
user_id,full_name,email_address
1,John Doe,john.doe@email.com
2,Jane Doe,jane.smith@email.com
3,Peter Jones,
```

---

## Section 2: Step-by-Step Testing Procedure

Follow these steps within the ETL Testing IDE.

### Step 1: Configure Data Sources
First, we need to tell the IDE where to find our data.

1.  Navigate to the **Data Source Connections** view.
2.  Create a new connection named `Source Customers`.
    *   **Type:** `CSV File`
    *   **Path:** Select the location of your `source_customers.csv` file.
3.  Create another new connection named `Target Users`.
    *   **Type:** `CSV File`
    *   **Path:** Select the location of your `target_users_good.csv` file.
4.  Save both connections.

### Step 2: Create a New ETL Test Case
Now, let's define the test itself.

1.  Navigate to the **Test Case Designer**.
2.  Create a new test case and name it `Customer to User Data Validation`.
3.  For the **Source**, select the `Source Customers` connection.
4.  For the **Target**, select the `Target Users` connection.

### Step 3: Define Validation Rules (The "Happy Path")
This is where we define the core logic of our test.

1.  **Add Rule 1: Row Count Reconciliation**
    *   **Rule Type:** `Row Count Match`
    *   **Description:** "Verify source and target row counts are identical."
    *   This rule will perform a `COUNT(*)` on both the source and target and assert that the numbers are equal.

2.  **Add Rule 2: Key Column Mapping**
    *   **Rule Type:** `Column Data Match`
    *   **Description:** "Verify customer ID matches user ID."
    *   **Source Column:** `id`
    *   **Target Column:** `user_id`
    *   This rule ensures that the primary identifiers remain consistent.

3.  **Add Rule 3: Full Name Transformation**
    *   **Rule Type:** `Custom Transformation`
    *   **Description:** "Verify full name is concatenated correctly."
    *   **Source Transformation:** `concat(first_name, ' ', last_name)`
    *   **Target Column:** `full_name`
    *   **Join/Lookup Key:** `id` = `user_id`
    *   This rule validates our string concatenation logic.

### Step 4: Execute the Test and Verify Pass
1.  Save the test case and click **Run Test**.
2.  The **Test Results** dashboard should appear.
3.  **Expected Outcome:** The overall test status is **`PASSED`**. All three validation rules show a green "Pass" status.

### Step 5: Test a Failure Scenario
Now let's see how the tool handles bad data.

1.  Navigate back to the **Data Source Connections** view.
2.  Edit the `Target Users` connection.
3.  Change the file path to point to `target_users_bad.csv`. Save the change.
4.  Navigate back to the `Customer to User Data Validation` test case.
5.  Click **Run Test** again (no need to change the rules).

### Step 6: Analyze the Failure
1.  **Expected Outcome:** The overall test status is **`FAILED`**.
2.  In the results view, you should see:
    *   **Row Count Reconciliation:** `PASSED` (as there are still 3 rows).
    *   **Key Column Mapping:** `PASSED` (the IDs still line up).
    *   **Full Name Transformation:** **`FAILED`**.
3.  Click on the failed "Full Name Transformation" rule to drill down.
4.  The details view should show you the exact row that caused the failure:
    *   **Lookup Key:** `user_id = 2`
    *   **Expected Value:** `Jane Smith`
    *   **Actual Value:** `Jane Doe`

This confirms that the tool has successfully identified the data quality issue from our faulty ETL process.
