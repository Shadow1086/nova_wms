package com.ck.nova.nova_wms.controller;

import com.ck.it.result.Result;
import com.ck.nova.nova_wms.dto.CargoOwnerFetchDto;
import com.ck.nova.nova_wms.service.WmsCargoOwnersService;
import com.ck.nova.nova_wms.vo.CargoOwnerFetchVo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Package: com.ck.nova.nova_wms.controller
 * Description:
 *
 * {@code @Author} Liang-ht
 * {@code @Create} 2026-2026/11/27 20:46
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cargo-owners")
public class CargoOwnersController {
	private final WmsCargoOwnersService wmsCargoOwnersService;

	@GetMapping
	public ResponseEntity<Result<List<CargoOwnerFetchVo>>> fetchCargoOwner(
			@RequestBody CargoOwnerFetchDto dto
			) {
		this.wmsCargoOwnersService.fetchCargoOwner(dto);
		return ResponseEntity.ok(Result.ok(null));
	}

}
