package com.wsh.hpu.search.config;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
  public class FaviconController {
      @GetMapping("/favicon.ico")
      public void favicon() {
          // 空方法，不返回任何内容
      }
  }