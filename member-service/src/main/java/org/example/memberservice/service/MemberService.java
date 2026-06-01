package org.example.memberservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.common.dto.MemberDTO;
import org.example.common.event.MemberCreatedEvent;
import org.example.memberservice.entity.Member;
import org.example.memberservice.repository.MemberRepository;
import org.example.memberservice.event.MemberEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@Slf4j
@RequiredArgsConstructor
public class MemberService {
    private final MemberRepository memberRepository;
    private final MemberEventPublisher memberEventPublisher;

    public MemberDTO createMember(MemberDTO dto) {
        if (dto.getFullName() == null || dto.getFullName().isBlank()) {
            throw new IllegalArgumentException("Member name cannot be empty.");
        }
        if (dto.getEmail() == null || dto.getEmail().isBlank()) {
            throw new IllegalArgumentException("Member email cannot be empty.");
        }

        Member member = Member.builder()
                .fullName(dto.getFullName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .registrationDate(dto.getRegistrationDate() != null ? dto.getRegistrationDate() : LocalDate.now())
                .build();

        Member saved = memberRepository.save(member);
        memberEventPublisher.publish(new MemberCreatedEvent(saved.getId(), saved.getFullName(), saved.getEmail(), saved.getPhone()));
        log.info("Created member id={}", saved.getId());
        return toDTO(saved);
    }

    public MemberDTO updateMember(Integer id, MemberDTO dto) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Member not found with ID: " + id));

        member.setFullName(dto.getFullName());
        member.setEmail(dto.getEmail());
        member.setPhone(dto.getPhone());
        if (dto.getRegistrationDate() != null) member.setRegistrationDate(dto.getRegistrationDate());
        return toDTO(memberRepository.save(member));
    }

    public void deleteMember(Integer id) {
        memberRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public MemberDTO getMember(Integer id) {
        return memberRepository.findById(id).map(this::toDTO)
                .orElseThrow(() -> new RuntimeException("Member not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public List<MemberDTO> getAllMembers() {
        return memberRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MemberDTO> searchMembers(String name) {
        return memberRepository.findByFullNameContainingIgnoreCase(name).stream().map(this::toDTO).collect(Collectors.toList());
    }

    private MemberDTO toDTO(Member member) {
        return MemberDTO.builder()
                .id(member.getId())
                .fullName(member.getFullName())
                .email(member.getEmail())
                .phone(member.getPhone())
                .registrationDate(member.getRegistrationDate())
                .build();
    }
}
