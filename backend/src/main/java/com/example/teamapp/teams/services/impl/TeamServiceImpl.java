package com.example.teamapp.teams.services.impl;

import com.example.teamapp.teams.domain.TeamMapper;
import com.example.teamapp.teams.domain.dtos.CreateTeamRequest;
import com.example.teamapp.teams.domain.dtos.TeamDto;
import com.example.teamapp.teams.domain.entity.Team;
import com.example.teamapp.teams.repository.TeamRepository;
import com.example.teamapp.teams.services.TeamService;
import com.example.teamapp.user.domain.UserMapper;
import com.example.teamapp.user.domain.dtos.UserDto;
import com.example.teamapp.user.domain.entity.User;
import com.example.teamapp.user.repository.UserRepository;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TeamServiceImpl implements TeamService {

    private final TeamRepository teamRepository;

    private final UserRepository userRepository;

    private final TeamMapper teamMapper;

    private final UserMapper userMapper;

    @Override
    @Transactional
    @CachePut(value = "teams", key = "#result.id")
    public TeamDto saveTeam(CreateTeamRequest createTeamRequest) {
        Team team = teamMapper.toEntity(createTeamRequest);
        if (!teamRepository.existsByName(team.getName())) {
            return teamMapper.toDto(teamRepository.save(team));
        }
        throw new EntityExistsException("This team already exists");
    }

    @Override
    public Page<TeamDto> getAllTeams(Pageable pageable) {
        Page<Team> pageOfTeams = teamRepository.findAll(pageable);
        return teamMapper.toDto(pageOfTeams);
    }

    @Override
    @Cacheable(value = "teams", key = "#teamId")
    public TeamDto getTeamById(UUID teamId) {
        Team foundTeam = teamRepository.findById(teamId)
                .orElseThrow(() -> new EntityNotFoundException("Team not found " + teamId));
        return teamMapper.toDto(foundTeam);
    }

    @Override
    @Caching(evict = { @CacheEvict(value = "teams", key = "#teamId"), @CacheEvict(value = "todoLists", key = "#teamId") })
    public void deleteTeamById(UUID teamId) {
        teamRepository.deleteById(teamId);
    }

    @Override
    @Transactional
    @CacheEvict(value = "teams", key = "#teamId")
    public List<UserDto> addMember(UUID teamId, UUID memberId) {
        Team actualTeam = teamRepository.findById(teamId)
                .orElseThrow(() -> new EntityNotFoundException("Team with id " + teamId + " does not exist"));
        List<User> listOfMembers = actualTeam.getMembers();
        User addedUser = userRepository.findById(memberId)
                        .orElseThrow(() -> new EntityNotFoundException("User with id " + memberId + " does not exist"));
        listOfMembers.add(addedUser);
        return userMapper.toDtoList(listOfMembers);
    }

    @Override
    @Transactional
    @CacheEvict(value = "teams", key = "#teamId")
    public List<UserDto> deleteMember(UUID teamId, UUID memberId, String loggedUserEmail) {
        User user = userRepository.findByEmail(loggedUserEmail)
                .orElseThrow(() -> new EntityNotFoundException("User with email " + loggedUserEmail + " not found"));
        Team actualTeam = teamRepository.findById(teamId)
                .orElseThrow(() -> new EntityNotFoundException("Team with id " + teamId + " does not exist"));
        if (user.getId().equals(actualTeam.getLeader().getId())) {
            List<User> listOfMembers = actualTeam.getMembers();
            User deletedUser = userRepository.findById(memberId)
                    .orElseThrow(() -> new EntityNotFoundException("User with id " + memberId + " does not exist"));
            listOfMembers.remove(deletedUser);
            return userMapper.toDtoList(listOfMembers);
        }
        throw new AccessDeniedException("You are not a leader of team " + actualTeam.getName());
    }
}
