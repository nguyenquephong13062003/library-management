package com.library.member.feature.member.mapper;

import com.library.member.feature.member.dto.MemberResponse;
import com.library.member.feature.member.dto.MemberSummaryResponse;
import com.library.member.feature.member.entity.Member;
import org.mapstruct.Mapper;

@Mapper
public interface MemberMapper {

  MemberResponse toResponse(Member member);

  MemberSummaryResponse toSummary(Member member);
}
