package cl.campuslab.bookings.repository;

import cl.campuslab.bookings.entity.Booking;
import cl.campuslab.bookings.enums.BookingStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository
        extends JpaRepository<Booking, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Booking b where b.id = :id")
    Optional<Booking> findLockedById(
            @Param("id") Long id
    );

    List<Booking> findByStatus(BookingStatus status);

    List<Booking> findByUserId(String userId);

    Optional<Booking> findByIdAndUserId(
            Long id,
            String userId
    );

    List<Booking> findByResourceId(Long resourceId);

    @Query("""
            select b.id
            from Booking b
            where b.status in :statuses
              and b.pendingStatus is null
              and b.stockReserved = true
              and b.endDateTime <= :now
            """)
    List<Long> findExpiredIds(
            @Param("statuses") List<BookingStatus> statuses,
            @Param("now") LocalDateTime now
    );

    @Query("""
            select b
            from Booking b
            where (:userId is null or b.userId = :userId)
              and (:resourceId is null or b.resourceId = :resourceId)
            order by b.createdAt desc
            """)
    List<Booking> findAllForReport(
            @Param("userId") String userId,
            @Param("resourceId") Long resourceId
    );
}