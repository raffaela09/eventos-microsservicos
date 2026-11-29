package br.edu.ifms.inscricoes_service.client;

import br.edu.ifms.inscricoes_service.dto.EventoRemotoDTO;
import br.edu.ifms.inscricoes_service.exception.RecursoNaoEncontradoException;
import br.edu.ifms.inscricoes_service.exception.RegraNegocioException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

// chama o eventos-service e espera a resposta antes de seguir
@Component
public class EventoClient {

    private final RestClient restClient;

    public EventoClient(@Value("${eventos.service.url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public EventoRemotoDTO buscarPorId(Long eventoId) {
        try {
            EventoRemotoDTO evento = restClient.get()
                    .uri("/api/eventos/{id}", eventoId)
                    .retrieve()
                    .body(EventoRemotoDTO.class);

            if (evento == null) {
                throw new RecursoNaoEncontradoException("Evento não encontrado com id: " + eventoId);
            }
            return evento;
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 404) {
                throw new RecursoNaoEncontradoException("Evento não encontrado com id: " + eventoId);
            }
            throw new RegraNegocioException("Não deu pra consultar o evento.");
        } catch (RestClientException ex) {
            throw new RegraNegocioException("O eventos-service não respondeu. Liga ele na porta 8081.");
        }
    }

    public void reservarVaga(Long eventoId) {
        try {
            restClient.post()
                    .uri("/api/eventos/{id}/reservar-vaga", eventoId)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException ex) {
            throw new RegraNegocioException("Não deu pra reservar a vaga.");
        } catch (RestClientException ex) {
            throw new RegraNegocioException("O eventos-service não respondeu. Liga ele na porta 8081.");
        }
    }

    public void liberarVaga(Long eventoId) {
        try {
            restClient.post()
                    .uri("/api/eventos/{id}/liberar-vaga", eventoId)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException ex) {
            throw new RegraNegocioException("Não deu pra devolver a vaga.");
        } catch (RestClientException ex) {
            throw new RegraNegocioException("O eventos-service não respondeu. Liga ele na porta 8081.");
        }
    }
}
