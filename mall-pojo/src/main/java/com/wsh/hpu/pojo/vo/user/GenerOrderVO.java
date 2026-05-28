package com.wsh.hpu.pojo.vo.user;

import com.wsh.hpu.pojo.entity.user.Order;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GenerOrderVO {
    private Order Order;

}
