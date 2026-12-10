package co.appointment.payload.requests;

public record RegisterUserRequest(String email, String firstName, String lastName, String password) {}
