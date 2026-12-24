package com.library.inventory.feature.bookcopy.mapper;

import com.library.inventory.feature.bookcopy.dto.BookCopyResponse;
import com.library.inventory.feature.bookcopy.dto.CopyReservationResponse;
import com.library.inventory.feature.bookcopy.entity.BookCopy;
import com.library.inventory.feature.bookcopy.entity.CopyReservation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface BookCopyMapper {

  BookCopyResponse toResponse(BookCopy copy);

  @Mapping(target = "bookCopyId", source = "bookCopy.id")
  @Mapping(target = "barcode", source = "bookCopy.barcode")
  CopyReservationResponse toResponse(CopyReservation reservation);
}
