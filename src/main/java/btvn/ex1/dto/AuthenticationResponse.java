package btvn.ex1.dto;

public record AuthenticationResponse(
        String accessToken,
        String refreshToken
) {
}
