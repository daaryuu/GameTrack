package gametrack.front.dto;

/**
 * Dados para alterar um item da biblioteca. Ao menos um deles deve ser informado.
 *
 * @param status novo status, ou nulo para mantê-lo
 * @param minutos minutos jogados na sessão, somados ao total pelo servidor, ou nulo
 * @see RF009
 */
public record AlteracaoItemDTO(Status status, Integer minutos) {
}
