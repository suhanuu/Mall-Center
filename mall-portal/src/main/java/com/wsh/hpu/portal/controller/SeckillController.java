 package com.wsh.hpu.portal.controller;

  import com.wsh.hpu.common.Api.Result;
  import com.wsh.hpu.pojo.vo.user.GenerOrderVO;
  import com.wsh.hpu.portal.service.SeckillService;
  import io.swagger.v3.oas.annotations.Operation;
  import io.swagger.v3.oas.annotations.tags.Tag;
  import jakarta.validation.constraints.Min;
  import jakarta.validation.constraints.NotBlank;
  import jakarta.validation.constraints.NotNull;
  import lombok.extern.slf4j.Slf4j;
  import org.springframework.beans.factory.annotation.Autowired;
  import org.springframework.web.bind.annotation.*;

  @Slf4j
  @RestController
  @RequestMapping("/seckill")
  @Tag(name = "秒杀系统")
  public class SeckillController {

      @Autowired
      private SeckillService seckillService;

      /**
       * 秒杀下单（核心接口）
       */
      @PostMapping("/place")
      @Operation(summary = "秒杀下单")
      public Result<GenerOrderVO> placeSeckillOrder(
              @RequestParam @NotNull Long skuId,
              @RequestParam @Min(1) Integer quantity,
              @RequestParam @NotBlank String idempotentKey) {
          log.info("秒杀下单: skuId={}, quantity={}", skuId, quantity);
          GenerOrderVO vo = seckillService.placeSeckillOrder(skuId, quantity, idempotentKey);
          return Result.success(vo);
      }

      /**
       * 管理端：预热秒杀库存到 Redis
       */
      @PostMapping("/admin/preheat/{skuId}")
      @Operation(summary = "预热秒杀库存到 Redis")
      public Result<String> preheatStock(@PathVariable Long skuId) {
          seckillService.preheatStock(skuId);
          return Result.success("预热成功");
      }
  }