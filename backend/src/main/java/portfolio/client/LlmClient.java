package portfolio.client;

import portfolio.model.ChatRequest;
import portfolio.util.ChatException;

import java.util.List;

/** Abstraccion del proveedor de IA (permite usar un cliente simulado en las pruebas). */
public interface LlmClient {

    String completar(List<ChatRequest.Mensaje> mensajes, double temperatura, int maxTokens)
            throws ChatException;
}
