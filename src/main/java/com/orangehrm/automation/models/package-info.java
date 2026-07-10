/**
 * Plain-data POJOs (Employee, User, LeaveRequest, ApiResponse&lt;T&gt;, ...) that
 * are Jackson-serializable and shared by the API layer, the data-driven readers
 * (Excel/CSV/JSON), and the builders. Models hold no behavior beyond simple
 * getters/equals/hashCode/toString — construction logic lives in {@code builders}.
 */
package com.orangehrm.automation.models;
