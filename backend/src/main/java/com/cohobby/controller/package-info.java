/**
 * HTTP layer (DD-01): REST controllers that map the operations of api/openapi.yaml.
 * Controllers validate input with Bean Validation, read the caller from the JWT and call
 * services only. They never call repositories or hold domain rules.
 */
package com.cohobby.controller;
