package biz.bidderdesk.postback.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan("biz.bidderdesk.postback.mapper")
public class MyBatisConfiguration {
}
