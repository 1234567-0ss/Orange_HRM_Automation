/**
 * Builder-pattern classes for constructing complex, optional-heavy objects with a
 * fluent, readable API: {@code EmployeeBuilder}, {@code UserBuilder},
 * {@code LeaveRequestBuilder}, and a REST Assured {@code RequestSpecBuilder}
 * wrapper. Chosen over telescoping constructors so tests can build only the
 * fields a given scenario cares about, e.g.
 * {@code Employee.builder().firstName("A").lastName("B").build()}.
 */
package com.orangehrm.automation.builders;
