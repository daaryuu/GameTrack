package gametrack.back.model;

/**
 * Dados enviados para alterar um item da biblioteca, ainda não validados. Ao menos um deles
 * deve ser informado.
 *
 * @param status novo status, ou nulo para mantê-lo
 * @param minutos minutos jogados na sessão, que são somados ao total, ou nulo
 * @see RF009
 */
public record AlteracaoItemDTO(String status, Integer minutos) {
}
