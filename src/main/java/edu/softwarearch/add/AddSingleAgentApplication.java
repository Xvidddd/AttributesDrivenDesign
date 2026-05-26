package edu.softwarearch.add;

import edu.softwarearch.add.agent.AddSingleAgent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class AddSingleAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(AddSingleAgentApplication.class, args);
    }

    @Bean
    ApplicationRunner assignmentRunner(AddSingleAgent agent, @Value("${add.auto-run:true}") boolean autoRun) {
        return new ApplicationRunner() {
            @Override
            public void run(ApplicationArguments args) {
                if (autoRun) {
                    agent.run();
                }
            }
        };
    }
}
