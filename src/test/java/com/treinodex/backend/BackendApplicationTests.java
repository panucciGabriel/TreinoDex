package com.treinodex.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "api.security.token.secret=chave-usada-somente-nos-testes")
class BackendApplicationTests {

	@Test
	void contextLoads() {
	}

}
