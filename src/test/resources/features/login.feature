Feature: Login
  As an OrangeHRM user
  I want to log in with valid or invalid credentials
  So that only authorized users reach the dashboard

  @smoke @regression
  Scenario: Successful login with valid credentials
    Given the user is on the OrangeHRM login page
    When the user logs in with username "Admin" and password "admin123"
    Then the user should land on the dashboard

  @regression
  Scenario: Login fails with invalid credentials
    Given the user is on the OrangeHRM login page
    When the user attempts to log in with username "Admin" and password "wrong-password"
    Then an error message "Invalid credentials" should be displayed

  @regression
  Scenario: Logout returns to the login page
    Given the user is on the OrangeHRM login page
    When the user logs in with username "Admin" and password "admin123"
    Then the user should land on the dashboard
    When the user logs out
    Then the user is on the OrangeHRM login page
