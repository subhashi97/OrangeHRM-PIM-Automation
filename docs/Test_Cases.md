# Test Case Design — OrangeHRM (Login > PIM > Logout)

Total: **48 automated** + **3 manual/future** cases. Type = Positive / Negative / Edge (boundary or unusual input). Same data is available as `Test_Cases.csv` (opens in Excel).

Test data values are generated at run time (unique names/ids) so tests never collide on the shared demo site.


## Login

| ID | Scenario | Type | Priority | Preconditions | Steps | Test Data | Expected Result | Suite | Automated test |
|---|---|---|---|---|---|---|---|---|---|
| TC_LOGIN_01 | Valid login | Positive | High | Login page open | 1. Enter valid username 2. Enter valid password 3. Click Login | Admin / admin123 | Dashboard page opens; header shows 'Dashboard' | Smoke | LoginTest.validLoginOpensDashboard |
| TC_LOGIN_02 | Invalid username | Negative | High | Login page open | 1. Enter invalid username 2. Enter valid password 3. Click Login | InvalidUser / admin123 | 'Invalid credentials' alert; stays on login page | Regression | LoginTest.invalidCredentialsShowError |
| TC_LOGIN_03 | Invalid password | Negative | High | Login page open | 1. Enter valid username 2. Enter wrong password 3. Click Login | Admin / WrongPass@123 | 'Invalid credentials' alert; stays on login page | Regression | LoginTest.invalidCredentialsShowError |
| TC_LOGIN_04 | Both fields empty | Negative | High | Login page open | 1. Leave both fields empty 2. Click Login | (empty) | 'Required' shown under both fields | Regression | LoginTest.emptyCredentialsShowRequiredErrors |
| TC_LOGIN_05 | Username empty | Negative | Medium | Login page open | 1. Leave username empty 2. Enter valid password 3. Click Login | (empty) / admin123 | 'Required' shown under username only | Regression | LoginTest.emptyUsernameShowsRequiredError |
| TC_LOGIN_06 | Password empty | Negative | Medium | Login page open | 1. Enter valid username 2. Leave password empty 3. Click Login | Admin / (empty) | 'Required' shown under password only | Regression | LoginTest.emptyPasswordShowsRequiredError |
| TC_LOGIN_07 | Password is masked | Edge | Low | Login page open | 1. Type text in the password field | SecretValue1 | Password input type is 'password' (characters hidden) | Regression | LoginTest.passwordFieldIsMasked |
| TC_LOGIN_08 | SQL-injection style input is rejected | Edge | Medium | Login page open | 1. Enter injection string in both fields 2. Click Login | ' OR '1'='1 | 'Invalid credentials'; no access granted | Regression | LoginTest.invalidCredentialsShowError |
| TC_LOGIN_09 | Forgot password link | Positive | Low | Login page open | 1. Click 'Forgot your password?' | - | Password reset page opens | Regression | LoginTest.forgotPasswordLinkOpensResetPage |

## Logout

| ID | Scenario | Type | Priority | Preconditions | Steps | Test Data | Expected Result | Suite | Automated test |
|---|---|---|---|---|---|---|---|---|---|
| TC_LOGOUT_01 | Logout from dashboard | Positive | High | Admin logged in | 1. Click user menu 2. Click Logout | - | Login page displayed | Smoke | LogoutTest.logoutFromDashboard |
| TC_LOGOUT_02 | Logout from inside PIM | Positive | Medium | Admin logged in, PIM open | 1. Click user menu 2. Click Logout | - | Login page displayed | Regression | LogoutTest.logoutFromPimModule |
| TC_LOGOUT_03 | Protected URL after logout | Negative | High | User logged out | 1. Open dashboard URL directly | - | Redirected to login page | Regression | LogoutTest.protectedPageNotAccessibleAfterLogout |
| TC_LOGOUT_04 | Browser Back after logout | Edge | Medium | User logged out | 1. Click browser Back 2. Reload the page | - | Session is not restored; reload shows login page. *Observation: Back alone shows the cached dashboard (bfcache) until reload; low-severity finding, raise with dev team* | Regression | LogoutTest.browserBackAfterLogoutDoesNotRestoreSession |
| TC_LOGOUT_05 | Dashboard URL without login | Negative | Medium | Fresh browser, no session | 1. Open dashboard URL directly | - | Redirected to login page | Regression | LogoutTest.dashboardNotAccessibleWithoutLogin |

## PIM - Add Employee

| ID | Scenario | Type | Priority | Preconditions | Steps | Test Data | Expected Result | Suite | Automated test |
|---|---|---|---|---|---|---|---|---|---|
| TC_ADD_01 | Add employee with mandatory fields only | Positive | High | Admin logged in | 1. PIM > Add Employee 2. Enter first and last name and unique Employee Id 3. Save | Generated names / 8-digit id | Employee saved; Personal Details opens with the entered name | Smoke | AddEmployeeTest.addEmployeeWithMandatoryFields |
| TC_ADD_02 | Add employee with first, middle, last name | Positive | Medium | Admin logged in | 1. Add Employee 2. Enter all three names and Employee Id 3. Save | Generated | Saved; header shows first and last name | Regression | AddEmployeeTest.addEmployeeWithAllNameFields |
| TC_ADD_03 | Add employee with login details | Positive | Medium | Admin logged in | 1. Add Employee 2. Enter names 3. Enable Create Login Details 4. Enter username/password/confirm 5. Save | user: auto+random, password Test@1234 | Employee and login saved; Personal Details opens | Regression | AddEmployeeTest.addEmployeeWithLoginDetails |
| TC_ADD_04 | First name is mandatory | Negative | High | Admin logged in | 1. Add Employee 2. Leave first name empty, enter last name 3. Save | first=(empty) | 'Required' under First Name; stays on Add Employee | Regression | AddEmployeeTest.firstNameIsRequired |
| TC_ADD_05 | Last name is mandatory | Negative | High | Admin logged in | 1. Add Employee 2. Enter first name, leave last name empty 3. Save | last=(empty) | 'Required' under Last Name | Regression | AddEmployeeTest.lastNameIsRequired |
| TC_ADD_06 | Empty form | Negative | Medium | Admin logged in | 1. Add Employee 2. Clear names 3. Save | (empty) | Two 'Required' messages (first and last name) | Regression | AddEmployeeTest.emptyFormShowsTwoRequiredErrors |
| TC_ADD_07 | Duplicate Employee Id | Negative | High | Admin logged in; employee with id X exists | 1. Add Employee 2. Enter names and existing id X 3. Save | id = existing | Error 'Employee Id already exists'; not saved | Regression | AddEmployeeTest.duplicateEmployeeIdIsRejected |
| TC_ADD_08 | First name 31 characters (max+1) | Edge | Medium | Admin logged in | 1. Add Employee 2. Enter 31-char first name 3. Save | 31 letters | 'Should not exceed 30 characters' | Regression | AddEmployeeTest.firstNameOver30CharactersIsRejected |
| TC_ADD_09 | First name 30 characters (max) | Edge | Medium | Admin logged in | 1. Add Employee 2. Enter 30-char first name 3. Save | 30 letters | Employee saved | Regression | AddEmployeeTest.firstNameWithExactly30CharactersIsAccepted |
| TC_ADD_10 | Employee Id 11 characters (max+1) | Edge | Medium | Admin logged in | 1. Add Employee 2. Enter 11-digit id 3. Save | 12345678901 | 'Should not exceed 10 characters' | Regression | AddEmployeeTest.employeeIdOver10CharactersIsRejected |
| TC_ADD_11 | Password and confirm password differ | Negative | Medium | Admin logged in | 1. Add Employee, enable login details 2. Enter different password and confirm 3. Save | Test@1234 vs Test@12349 | 'Passwords do not match' | Regression | AddEmployeeTest.passwordMismatchIsRejected |
| TC_ADD_12 | Password shorter than 7 characters | Edge | Medium | Admin logged in | 1. Enable login details 2. Enter 3-char password 3. Save | Ab1 | Error mentioning 'at least 7' characters | Regression | AddEmployeeTest.shortPasswordIsRejected |
| TC_ADD_13 | Username shorter than 5 characters | Edge | Medium | Admin logged in | 1. Enable login details 2. Enter 3-char username 3. Save | abc | Error mentioning 'at least 5' characters | Regression | AddEmployeeTest.shortUsernameIsRejected |
| TC_MAN_01 | Upload profile photo (jpg/png, size limit, wrong file type) | Edge | Low | Admin logged in | Upload valid / oversized / unsupported file | various files | Valid accepted; others rejected with message | Not automated | Manual (file-upload dialog, low ROI) |
| TC_MAN_02 | Login with the newly created employee user | Positive | Medium | Employee with login details exists | Log out; log in with new credentials | created user | Login succeeds with ESS role | Not automated | Manual (needs persistent data on shared demo) |

## PIM - Employee List

| ID | Scenario | Type | Priority | Preconditions | Steps | Test Data | Expected Result | Suite | Automated test |
|---|---|---|---|---|---|---|---|---|---|
| TC_LIST_01 | List opens with records | Positive | High | Admin logged in | 1. Click PIM in the side menu | - | 'Employee Information' heading; '... Found' count; rows displayed | Smoke | EmployeeListTest.employeeListPageLoads |
| TC_LIST_02 | Search by Employee Id | Positive | High | Admin logged in; employee exists | 1. Enter Employee Id 2. Click Search | new employee id | Exactly 1 record: '(1) Record Found' | Regression | EmployeeListTest.searchByEmployeeIdFindsEmployee |
| TC_LIST_03 | Search by Employee Name | Positive | High | Admin logged in; employee exists | 1. Type full name 2. Pick suggestion 3. Search | first + last name | Employee appears in results | Regression | EmployeeListTest.searchByEmployeeNameFindsEmployee |
| TC_LIST_04 | Unknown Employee Id | Negative | Medium | Admin logged in | 1. Enter non-existent id 2. Search | 0000000000 | 'No Records Found'; zero rows | Regression | EmployeeListTest.searchUnknownEmployeeIdShowsNoRecords |
| TC_LIST_05 | Reset clears filters | Positive | Medium | Admin logged in; filter applied | 1. Search unknown id 2. Click Reset | 0000000000 | Id field cleared; full list shown again | Regression | EmployeeListTest.resetClearsSearchFilters |
| TC_LIST_06 | Delete employee | Positive | High | Admin logged in; employee exists | 1. Search id 2. Click delete icon 3. Confirm 4. Search id again | new employee id | 'No Records Found' for the deleted id | Regression | EmployeeListTest.deleteEmployeeRemovesItFromList |
| TC_LIST_07 | Name that matches no employee | Negative | Medium | Admin logged in | 1. Type random text in Employee Name 2. Click Search without choosing a suggestion | random letters | 'No Records Found'; empty list | Regression | EmployeeListTest.unknownEmployeeNameReturnsNoRecords |

## PIM - Reports

| ID | Scenario | Type | Priority | Preconditions | Steps | Test Data | Expected Result | Suite | Automated test |
|---|---|---|---|---|---|---|---|---|---|
| TC_REP_01 | Reports page opens | Positive | High | Admin logged in | 1. PIM > Reports | - | 'Employee Reports' heading; predefined reports listed | Smoke | PimReportsTest.reportsPageLoads |
| TC_REP_02 | Search existing report | Positive | Medium | Admin logged in | 1. Read first report name 2. Search by that name | first listed report | Report listed; '... Found' shown | Regression | PimReportsTest.searchExistingReportByName |
| TC_REP_03 | Search unknown report | Negative | Medium | Admin logged in | 1. Search random report name | random letters | No rows (or 'Invalid' on field) | Regression | PimReportsTest.searchUnknownReportShowsNoResult |
| TC_REP_04 | Create and delete a custom report | Positive | High | Admin logged in | 1. Reports > Add 2. Enter name 3. Add field Personal > Employee Id 4. Save 5. Search 6. Delete | AutoReport+random | 'Successfully Saved'; report listed; removed after delete | Regression | PimReportsTest.createAndDeleteCustomReport |
| TC_REP_05 | Report name mandatory | Negative | Medium | Admin logged in | 1. Reports > Add 2. Add a display field 3. Save without name | (empty) | 'Required' under Report Name; stays on form | Regression | PimReportsTest.reportNameIsRequired |
| TC_REP_06 | Duplicate report name | Negative | Medium | Admin logged in; report exists | 1. Create report 2. Create another with same name | same name | Error 'already exists' | Regression | PimReportsTest.duplicateReportNameIsRejected |
| TC_MAN_03 | Run a predefined report and export | Positive | Low | Admin logged in | Open a report; check output table | - | Report output renders | Not automated | Manual / future scope |

## PIM - Custom Fields

| ID | Scenario | Type | Priority | Preconditions | Steps | Test Data | Expected Result | Suite | Automated test |
|---|---|---|---|---|---|---|---|---|---|
| TC_CF_01 | Page opens from Configuration menu | Positive | High | Admin logged in | 1. PIM > Configuration > Custom Fields | - | 'Custom Fields' heading and Add button shown | Smoke | CustomFieldsTest.customFieldsPageLoads |
| TC_CF_02 | Add Text or Number field | Positive | High | Admin logged in; fewer than 10 custom fields | 1. Add 2. Enter name 3. Screen = Personal Details 4. Type = Text or Number 5. Save | AutoText+random | Field listed | Regression | CustomFieldsTest.addTextCustomField |
| TC_CF_03 | Add Drop Down field | Positive | Medium | Admin logged in; fewer than 10 custom fields | 1. Add 2. Name, Screen 3. Type = Drop Down 4. Options 5. Save | Red,Green,Blue | Field listed | Regression | CustomFieldsTest.addDropDownCustomField |
| TC_CF_04 | Delete custom field | Positive | Medium | Admin logged in; custom field exists | 1. Click delete icon on the field 2. Confirm | created field | Field removed from list | Regression | CustomFieldsTest.deleteCustomField |
| TC_CF_05 | Cancel does not save | Positive | Low | Admin logged in | 1. Add 2. Fill form 3. Click Cancel | AutoCancel+random | Returns to list; field not created | Regression | CustomFieldsTest.cancelDoesNotSaveCustomField |
| TC_CF_06 | Empty form | Negative | High | Admin logged in | 1. Add 2. Click Save with nothing filled | (empty) | Three 'Required' messages (Name, Screen, Type) | Regression | CustomFieldsTest.emptyFormShowsRequiredErrors |
| TC_CF_07 | Drop Down without options | Negative | Medium | Admin logged in | 1. Add 2. Name, Screen, Type = Drop Down 3. Save without options | options=(empty) | 'Required' on Select Options | Regression | CustomFieldsTest.dropDownWithoutOptionsShowsRequiredError |
| TC_CF_08 | Duplicate field name | Negative | Medium | Admin logged in; field exists | 1. Create field 2. Create another with same name | same name | Error 'already exists' | Regression | CustomFieldsTest.duplicateCustomFieldNameIsRejected |

## Coverage summary

| Type | Count |
|---|---|
| Positive | 20 |
| Negative | 20 |
| Edge | 8 |
| **Total automated** | **48** |

Smoke: 6 tests · Regression: 42 tests.
