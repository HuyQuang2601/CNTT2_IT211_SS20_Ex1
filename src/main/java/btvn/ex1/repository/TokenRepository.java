package btvn.ex1.repository;

import btvn.ex1.entity.Token;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TokenRepository extends JpaRepository<Token, Long> {

    Optional<Token> findByTokenValue(String tokenValue);

    @Query("""
            select token
            from Token token
            where token.employee.id = :employeeId
              and token.expired = false
              and token.revoked = false
            """)
    List<Token> findAllValidTokensByEmployeeId(@Param("employeeId") Long employeeId);
}
