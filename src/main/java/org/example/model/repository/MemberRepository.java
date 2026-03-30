package org.example.model.repository;

import org.example.model.entity.Member;

import java.util.List;
import java.util.Optional;

public interface MemberRepository {

    void save(Member member);
    void update(Member member);
    void delete(int id);
    Optional<Member> findById(int id);
    List<Member> findAll();
    List<Member> findByName(String name);
}
