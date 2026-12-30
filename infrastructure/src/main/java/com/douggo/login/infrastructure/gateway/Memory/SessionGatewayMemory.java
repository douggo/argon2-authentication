package com.douggo.login.infrastructure.gateway.Memory;

import com.douggo.login.application.gateway.SessionGateway;
import com.douggo.login.domain.entity.Session;
import com.douggo.login.domain.entity.User;
import com.douggo.login.infrastructure.gateway.mappers.SessionMapper;
import com.douggo.login.infrastructure.persistence.session.SessionEntity;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class SessionGatewayMemory implements SessionGateway {

    private final SessionMapper mapper;
    private final List<SessionEntity> repository;
    private final Clock clock;

    public SessionGatewayMemory(SessionMapper mapper, List<SessionEntity> repository, Clock clock) {
        this.mapper = mapper;
        this.repository = repository;
        this.clock = clock;
    }

    @Override
    public Session createSession(User user) {
        LocalDateTime createdAt = LocalDateTime.now(this.clock);

        SessionEntity sessionEntity = this.mapper.toEntity(Session.of(
                UUID.randomUUID(),
                user,
                createdAt,
                createdAt.plusHours(12),
                false
        ));

        this.repository.add(sessionEntity);

        return this.mapper.toDomain(sessionEntity);
    }

}
