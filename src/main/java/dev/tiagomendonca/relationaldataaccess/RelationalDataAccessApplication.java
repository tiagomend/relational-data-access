package dev.tiagomendonca.relationaldataaccess;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootApplication
public class RelationalDataAccessApplication implements CommandLineRunner {

	private static final Logger log = LoggerFactory.getLogger(RelationalDataAccessApplication.class);

	public static void main(String[] args) {
		SpringApplication.run(RelationalDataAccessApplication.class, args);
	}

	@Autowired
	JdbcTemplate jdbcTemplate;

	@Override
	public void run(String... strings) throws Exception {
		log.info("Criando tabelas...");

		jdbcTemplate.execute("DROP TABLE customers IF EXISTS");
		jdbcTemplate.execute("CREATE TABLE customers(" +
			"id SERIAL, first_name VARCHAR(255), last_name VARCHAR(255))");
		
		// Divide a matriz de nomes inteiros em uma matriz de nomes e sobrenomes
		List<Object[]> splitUpNames = Arrays.asList("John Woo", "Jeff Dean", "Josh Bloch", "Josh Long")
			.stream()
			.map(name -> name.split(" "))
			.collect(Collectors.toList());

		splitUpNames.forEach(name -> {
			log.info(String.format("Inserindo registros para  %s %s", name[0], name[1]));
		});

		jdbcTemplate.batchUpdate("INSERT INTO customers(first_name, last_name) VALUES (?,?)", splitUpNames);

		log.info("Consultando registro onde primeiro nome = 'Josh':");

		jdbcTemplate.query(
			"SELECT id, first_name, last_name FROM customers WHERE first_name = ?",
			(rs, rowNum) -> new Customer(
				rs.getLong("id"),
				rs.getString("first_name"),
				rs.getString("last_name")),
			"Josh"
		).forEach(customer -> log.info(customer.toString()));
	}
}
