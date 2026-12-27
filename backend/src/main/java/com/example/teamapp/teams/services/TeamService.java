package com.example.teamapp.teams.services;

import com.example.teamapp.teams.domain.dtos.CreateTeamRequest;
import com.example.teamapp.teams.domain.dtos.TeamDto;
import com.example.teamapp.teams.domain.entity.Team;
import com.example.teamapp.user.domain.dtos.UserDto;
import com.example.teamapp.user.domain.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface TeamService {
    TeamDto saveTeam(CreateTeamRequest createTeamRequest);
    Page<TeamDto> getAllTeams(Pageable pageable);
    TeamDto getTeamById(UUID teamId);
    void deleteTeamById(UUID teamId);

    List<UserDto> addMember(UUID teamId, UUID memberId);
    List<UserDto> deleteMember(UUID teamId, UUID memberId, String name);
}
