package com.library.member.feature.member.dto;

import com.library.member.feature.member.entity.CardStatus;
import jakarta.validation.constraints.Size;
import java.util.Set;

/** Query parameters of the member list. */
public record MemberSearchRequest(@Size(max = 100) String q, Set<CardStatus> cardStatus) {}
