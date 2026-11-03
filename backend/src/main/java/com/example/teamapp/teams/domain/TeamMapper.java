package com.example.teamapp.teams.domain;

import com.example.teamapp.teams.domain.dtos.CreateTeamRequest;
import com.example.teamapp.teams.domain.dtos.TeamDto;
import com.example.teamapp.teams.domain.entity.Team;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.springframework.data.domain.Page;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TeamMapper {
    Team toEntity(CreateTeamRequest createTeamRequest);
    TeamDto toDto(Team team);

    default Page<TeamDto> toDto(Page<Team> page) {
        if (page == null) {
            return null;
        }
        return page.map(this::toDto);
    }
}
