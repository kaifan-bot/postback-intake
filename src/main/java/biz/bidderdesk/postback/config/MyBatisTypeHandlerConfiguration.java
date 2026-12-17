package biz.bidderdesk.postback.config;

import org.apache.ibatis.type.InstantTypeHandler;
import org.apache.ibatis.type.OffsetDateTimeTypeHandler;
import org.apache.ibatis.type.TypeHandlerRegistry;
import org.mybatis.spring.boot.autoconfigure.ConfigurationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Instant;

@Configuration
public class MyBatisTypeHandlerConfiguration {

    @Bean
    public ConfigurationCustomizer instantTypeHandlerCustomizer() {
        return new ConfigurationCustomizer() {
            @Override
            public void customize(org.apache.ibatis.session.Configuration configuration) {
                TypeHandlerRegistry typeHandlerRegistry = configuration.getTypeHandlerRegistry();
                typeHandlerRegistry.register(Instant.class, InstantTypeHandler.class);
                typeHandlerRegistry.register(OffsetDateTimeTypeHandler.class);
            }
        };
    }
}
