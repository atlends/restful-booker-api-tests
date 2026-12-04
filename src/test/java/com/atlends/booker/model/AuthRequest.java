package com.atlends.booker.model;

/** POST /auth isteğinin body'si: {"username": "...", "password": "..."} */
public record AuthRequest(String username, String password) {
}
