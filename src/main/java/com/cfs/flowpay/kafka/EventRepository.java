
package com.cfs.flowpay.kafka;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface EventRepository extends JpaRepository<Event, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Event e where e.id = :id")
    Optional<Event> lockById(@Param("id") String id);

    @Query("""
        select e from Event e
        where e.publishedAt is null
        and (e.nextAttemptAt is null or e.nextAttemptAt <= :now)
        order by e.createdAt asc
        """)
    List<Event> findPendingEvents(
            @Param("now") Instant now
    );

    List<Event> findTop50ByConsumedAtIsNullOrderByCreatedAtAsc();
}
