package dev.smilevgamer.shortlink.project.config;

import com.alibaba.csp.sentinel.slots.block.RuleConstant;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 初始化限流配置
 */
@Slf4j
@Component
public class SentinelRuleConfig implements InitializingBean {

    /**
     * 限流总开关，与 admin 用户流量风控共用 short-link.flow-limit.enable，压测真实 QPS/TPS 时可经配置临时关闭
     */
    @Value("${short-link.flow-limit.enable:true}")
    private Boolean enable;

    /**
     * 创建短链接接口限流 QPS 阈值
     */
    @Value("${short-link.flow-limit.qps:1}")
    private Double qps;

    @Override
    public void afterPropertiesSet() throws Exception {
        List<FlowRule> rules = new ArrayList<>();
        if (Boolean.TRUE.equals(enable)) {
            FlowRule createOrderRule = new FlowRule();
            createOrderRule.setResource("create_short-link");
            createOrderRule.setGrade(RuleConstant.FLOW_GRADE_QPS);
            createOrderRule.setCount(qps);
            rules.add(createOrderRule);
        }
        FlowRuleManager.loadRules(rules);
        log.info("创建短链接接口 Sentinel 限流{}，QPS 阈值 {}", Boolean.TRUE.equals(enable) ? "已开启" : "已关闭", qps);
    }
}
