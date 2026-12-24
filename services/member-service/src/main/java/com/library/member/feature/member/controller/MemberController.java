package com.library.member.feature.member.controller;

import com.library.member.common.persistence.PageQuery;
import com.library.member.common.response.ApiResponse;
import com.library.member.feature.member.dto.CreateMemberRequest;
import com.library.member.feature.member.dto.MemberResponse;
import com.library.member.feature.member.dto.MemberSearchRequest;
import com.library.member.feature.member.dto.MemberSummaryResponse;
import com.library.member.feature.member.dto.UpdateMemberRequest;
import com.library.member.feature.member.service.MemberService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/members")
@RequiredArgsConstructor
public class MemberController {

  private final MemberService memberService;

  @GetMapping
  public ApiResponse<List<MemberSummaryResponse>> search(
      @Valid @ParameterObject MemberSearchRequest request, @Valid @ParameterObject PageQuery page) {
    return ApiResponse.of(memberService.search(request, page));
  }

  @GetMapping("/me")
  public ApiResponse<MemberResponse> getMine() {
    return ApiResponse.of(memberService.getMine());
  }

  @GetMapping("/{id}")
  public ApiResponse<MemberResponse> getById(@PathVariable UUID id) {
    return ApiResponse.of(memberService.getById(id));
  }

  @PostMapping
  public ResponseEntity<ApiResponse<MemberResponse>> create(
      @Valid @RequestBody CreateMemberRequest request) {
    MemberResponse member = memberService.create(request);
    return ResponseEntity.created(URI.create("/api/v1/members/" + member.id()))
        .body(ApiResponse.of(member));
  }

  @PutMapping("/{id}")
  public ApiResponse<MemberResponse> update(
      @PathVariable UUID id, @Valid @RequestBody UpdateMemberRequest request) {
    return ApiResponse.of(memberService.update(id, request));
  }

  @PostMapping("/{id}/suspend")
  public ApiResponse<MemberResponse> suspendCard(@PathVariable UUID id) {
    return ApiResponse.of(memberService.suspendCard(id));
  }

  @PostMapping("/{id}/reactivate")
  public ApiResponse<MemberResponse> reactivateCard(@PathVariable UUID id) {
    return ApiResponse.of(memberService.reactivateCard(id));
  }

  @PostMapping("/{id}/close")
  public ApiResponse<MemberResponse> closeCard(@PathVariable UUID id) {
    return ApiResponse.of(memberService.closeCard(id));
  }
}
