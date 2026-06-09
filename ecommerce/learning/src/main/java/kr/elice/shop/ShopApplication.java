package kr.elice.shop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** 이커머스 모놀리식 진입점입니다. 단일 배포 단위 안에서 여섯 bounded context 가 협력합니다. */
@SpringBootApplication
public class ShopApplication {
    public static void main(String[] args) {
        SpringApplication.run(ShopApplication.class, args);
    }
}
