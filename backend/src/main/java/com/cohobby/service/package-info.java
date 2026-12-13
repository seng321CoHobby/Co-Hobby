/**
 * Domain layer (DD-01): business rules such as OWNER-only mutations (403), vacancy and
 * duplicate checks (409) and sequential project stages (409). Services call repositories only
 * and signal failures by throwing {@link com.cohobby.error.ApiException} subclasses.
 */
package com.cohobby.service;
