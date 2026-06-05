package com.wsh.hpu.pojo.vo.user;


import com.wsh.hpu.pojo.entity.user.UmsMemberReceiveAddress;
import com.wsh.hpu.pojo.entity.user.UserOrderDetail;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserOrderDetailVO {
    private List<UserOrderDetail> cartPromotionList;

    private UmsMemberReceiveAddress umsMemberReceiveAddress;

    private BigDecimal totalAmount;

    private BigDecimal payAmount;

}
