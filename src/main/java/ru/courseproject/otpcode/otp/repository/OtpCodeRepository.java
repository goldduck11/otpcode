package ru.courseproject.otpcode.otp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.courseproject.otpcode.otp.enums.OtpStatus;
import ru.courseproject.otpcode.otp.model.OtpCode;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OtpCodeRepository extends JpaRepository<OtpCode, Long> {

    @Modifying
    @Query("""
            update OtpCode o
            set o.status = :expiredStatus
            where o.userId = :userId
              and o.status = :activeStatus
              and ((:operationId is null and o.operationId is null) or o.operationId = :operationId)
            """)
    int expireActiveForOperationInternal(@Param("userId") Long userId,
                                         @Param("operationId") String operationId,
                                         @Param("expiredStatus") OtpStatus expiredStatus,
                                         @Param("activeStatus") OtpStatus activeStatus);

    default int expireActiveForOperation(Long userId, String operationId) {
        return expireActiveForOperationInternal(userId, operationId, OtpStatus.EXPIRED, OtpStatus.ACTIVE);
    }

    @Query("""
            select o
            from OtpCode o
            where o.userId = :userId
              and o.code = :code
              and o.status = :activeStatus
              and ((:operationId is null and o.operationId is null) or o.operationId = :operationId)
            order by o.id desc
            """)
    List<OtpCode> findActiveCodesInternal(@Param("userId") Long userId,
                                          @Param("operationId") String operationId,
                                          @Param("code") String code,
                                          @Param("activeStatus") OtpStatus activeStatus);

    default List<OtpCode> findActiveCodes(Long userId, String operationId, String code) {
        return findActiveCodesInternal(userId, operationId, code, OtpStatus.ACTIVE);
    }

    default Optional<OtpCode> findActiveCode(Long userId, String operationId, String code) {
        return findActiveCodes(userId, operationId, code).stream().findFirst();
    }

    @Modifying
    @Query("""
            update OtpCode o
            set o.status = :usedStatus,
                o.usedAt = :usedAt
            where o.id = :id
              and o.status = :activeStatus
            """)
    int markUsedInternal(@Param("id") Long id,
                         @Param("usedAt") LocalDateTime usedAt,
                         @Param("usedStatus") OtpStatus usedStatus,
                         @Param("activeStatus") OtpStatus activeStatus);

    default int markUsed(Long id, LocalDateTime usedAt) {
        return markUsedInternal(id, usedAt, OtpStatus.USED, OtpStatus.ACTIVE);
    }

    @Modifying
    @Query("""
            update OtpCode o
            set o.status = :expiredStatus
            where o.id = :id
              and o.status = :activeStatus
            """)
    int markExpiredInternal(@Param("id") Long id,
                            @Param("expiredStatus") OtpStatus expiredStatus,
                            @Param("activeStatus") OtpStatus activeStatus);

    default int markExpired(Long id) {
        return markExpiredInternal(id, OtpStatus.EXPIRED, OtpStatus.ACTIVE);
    }

    @Modifying
    @Query("""
            update OtpCode o
            set o.status = :expiredStatus
            where o.status = :activeStatus
              and o.expiresAt <= :now
            """)
    int expireAllPastDueInternal(@Param("now") LocalDateTime now,
                                 @Param("expiredStatus") OtpStatus expiredStatus,
                                 @Param("activeStatus") OtpStatus activeStatus);

    default int expireAllPastDue(LocalDateTime now) {
        return expireAllPastDueInternal(now, OtpStatus.EXPIRED, OtpStatus.ACTIVE);
    }
}
