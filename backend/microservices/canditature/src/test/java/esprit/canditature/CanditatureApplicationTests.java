package esprit.canditature;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Eureka desactive pendant les tests : pas besoin de lancer le serveur Eureka pour "mvn test"
// (comme dans les tests de Candidat et de Job).
@SpringBootTest(properties = "eureka.client.enabled=false")
class CanditatureApplicationTests {

	@Test
	void contextLoads() {
	}

}
