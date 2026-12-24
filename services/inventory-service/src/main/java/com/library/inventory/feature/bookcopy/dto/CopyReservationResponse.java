package com.library.inventory.feature.bookcopy.dto;

import java.util.UUID;

public record CopyReservationResponse(
    UUID loanId, UUID bookCopyId, String barcode, String status) {}
