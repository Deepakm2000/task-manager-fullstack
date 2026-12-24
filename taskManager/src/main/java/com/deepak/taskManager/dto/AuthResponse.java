// AuthResponse.java
package com.deepak.taskManager.dto;

public record AuthResponse(String token, String name, String email, String role) { }