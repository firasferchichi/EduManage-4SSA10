package tn.unicore.edumanage.frais.integration;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FraisRabbitConfiguration {
    @Bean
    TopicExchange edumanageEventsExchange() {
        return new TopicExchange("edumanage.events", true, false);
    }

    @Bean
    Queue etudiantInscritQueue() {
        return new Queue("frais.etudiant.inscrit", true);
    }

    @Bean
    Queue empruntRetardQueue() {
        return new Queue("frais.emprunt.retard", true);
    }

    @Bean
    Binding etudiantInscritBinding(Queue etudiantInscritQueue, TopicExchange edumanageEventsExchange) {
        return BindingBuilder.bind(etudiantInscritQueue).to(edumanageEventsExchange).with("etudiant.inscrit");
    }

    @Bean
    Binding empruntRetardBinding(Queue empruntRetardQueue, TopicExchange edumanageEventsExchange) {
        return BindingBuilder.bind(empruntRetardQueue).to(edumanageEventsExchange).with("emprunt.retard");
    }

    @Bean
    JacksonJsonMessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
