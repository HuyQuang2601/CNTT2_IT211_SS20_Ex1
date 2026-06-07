package btvn.ex1.service;

import btvn.ex1.dto.AuthenticationRequest;
import btvn.ex1.dto.AuthenticationResponse;
import btvn.ex1.dto.RefreshTokenRequest;
import btvn.ex1.entity.Employee;
import btvn.ex1.entity.Token;
import btvn.ex1.entity.TokenType;
import btvn.ex1.repository.EmployeeRepository;
import btvn.ex1.repository.TokenRepository;
import jakarta.transaction.Transactional;
import java.util.List;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final EmployeeRepository employeeRepository;
    private final TokenRepository tokenRepository;
    private final JwtService jwtService;

    public AuthService(
            AuthenticationManager authenticationManager,
            EmployeeRepository employeeRepository,
            TokenRepository tokenRepository,
            JwtService jwtService
    ) {
        this.authenticationManager = authenticationManager;
        this.employeeRepository = employeeRepository;
        this.tokenRepository = tokenRepository;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthenticationResponse login(AuthenticationRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        Employee employee = employeeRepository.findByUsername(request.username())
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));

        String accessToken = jwtService.generateAccessToken(employee);
        String refreshToken = jwtService.generateRefreshToken(employee);
        saveToken(accessToken, TokenType.ACCESS, employee);
        saveToken(refreshToken, TokenType.REFRESH, employee);

        return new AuthenticationResponse(accessToken, refreshToken);
    }

    @Transactional
    public AuthenticationResponse refresh(RefreshTokenRequest request) {
        Token storedRefreshToken = tokenRepository.findByTokenValue(request.refreshToken())
                .filter(token -> token.getTokenType() == TokenType.REFRESH)
                .filter(token -> !token.isExpired() && !token.isRevoked())
                .orElseThrow(() -> new IllegalArgumentException("Refresh token is invalid or revoked"));

        if (!jwtService.isTokenUnexpired(request.refreshToken())) {
            storedRefreshToken.setExpired(true);
            tokenRepository.save(storedRefreshToken);
            throw new IllegalArgumentException("Refresh token is expired");
        }

        Employee employee = storedRefreshToken.getEmployee();
        String accessToken = jwtService.generateAccessToken(employee);
        saveToken(accessToken, TokenType.ACCESS, employee);

        return new AuthenticationResponse(accessToken, request.refreshToken());
    }

    @Transactional
    public void logout(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            SecurityContextHolder.clearContext();
            return;
        }

        Employee employee = employeeRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("Employee not found"));

        List<Token> revokedTokens = tokenRepository.findAllValidTokensByEmployeeId(employee.getId()).stream()
                .peek(token -> {
                    token.setRevoked(true);
                    token.setExpired(true);
                })
                .toList();

        tokenRepository.saveAll(revokedTokens);
        SecurityContextHolder.clearContext();
    }

    private void saveToken(String tokenValue, TokenType tokenType, Employee employee) {
        tokenRepository.save(new Token(tokenValue, tokenType, employee));
    }
}
