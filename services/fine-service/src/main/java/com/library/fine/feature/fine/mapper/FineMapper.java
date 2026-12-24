package com.library.fine.feature.fine.mapper;

import com.library.fine.feature.fine.dto.FinePolicyResponse;
import com.library.fine.feature.fine.dto.FineResponse;
import com.library.fine.feature.fine.entity.Fine;
import com.library.fine.feature.fine.entity.FinePolicy;
import org.mapstruct.Mapper;

@Mapper
public interface FineMapper {

  FineResponse toResponse(Fine fine);

  FinePolicyResponse toResponse(FinePolicy policy);
}
