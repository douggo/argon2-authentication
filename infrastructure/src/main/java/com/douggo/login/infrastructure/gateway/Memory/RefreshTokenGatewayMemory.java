package com.douggo.login.infrastructure.gateway.Memory;

import com.douggo.login.application.gateway.RefreshTokenGateway;
import com.douggo.login.domain.entity.RefreshToken;
import com.douggo.login.domain.entity.Session;
import com.douggo.login.infrastructure.gateway.mappers.RefreshTokenMapper;
import com.douggo.login.infrastructure.persistence.refreshToken.RefreshTokenEntity;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

public class RefreshTokenGatewayMemory implements RefreshTokenGateway {

    private final List<RefreshTokenEntity> repository;
    private final RefreshTokenMapper mapper;
    private final Clock clock;

    public RefreshTokenGatewayMemory(RefreshTokenMapper mapper, List<RefreshTokenEntity> repository, Clock clock) {
        this.repository = repository;
        this.mapper = mapper;
        this.clock = clock;
    }

    @Override
    public RefreshToken generateRefreshToken(Session session) {
        RefreshToken refreshToken = RefreshToken.of(
                UUID.randomUUID(),
                session,
                LocalDateTime.now(this.clock).plusMinutes(15),
                Boolean.FALSE,
                Boolean.FALSE
        );

        this.repository.add(this.mapper.toEntity(refreshToken));
        return refreshToken;
    }

    @Override
    public RefreshToken getFrom(UUID refreshToken) {
        return this.mapper.toDomain(
                this.repository.stream()
                        .filter(r -> r.getId().equals(refreshToken))
                        .findFirst()
                        .orElseThrow(() -> new IllegalAccessError("Error while validating data from request"))
        );
    }

    @Override
    public void markAsUsed(RefreshToken refreshToken) {
        RefreshTokenEntity entity = this.mapper.toEntity(refreshToken);
        this.repository.remove(entity);
        entity.setUsed(Boolean.TRUE);
        this.repository.add(entity);
    }
}
