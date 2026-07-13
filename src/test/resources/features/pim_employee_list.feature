Feature: PIM Employee List
  As an admin
  I want to filter the employee list
  So that I can find current and past employees

  @regression
  Scenario: Filter employee list to include past employees
    Given the admin is logged in and on the dashboard
    When the admin navigates to the PIM employee list
    And filters the list to "Current and Past Employees"
    Then the Include filter should show "Current and Past Employees"
    And at least one employee row should be visible

  @regression
  Scenario: Cancel the delete confirmation for an employee
    Given the admin is logged in and on the dashboard
    When the admin navigates to the PIM employee list
    And opens the delete confirmation for the first employee
    Then the delete confirmation dialog should be visible
    When the admin cancels the delete confirmation
    Then at least one employee row should be visible
