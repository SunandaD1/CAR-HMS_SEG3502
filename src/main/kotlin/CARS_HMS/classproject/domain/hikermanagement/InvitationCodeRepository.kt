package CARS_HMS.classproject.domain.hikermanagement

interface InvitationCodeRepository {
    fun findByCode(code: String): InvitationCode?
    fun save(invitationCode: InvitationCode)
}
