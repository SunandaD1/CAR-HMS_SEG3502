package CARS_HMS.classproject.stubs

import CARS_HMS.classproject.domain.hikermanagement.*

class InvitationCodeRepositoryStub : InvitationCodeRepository {
    private val codes = mutableMapOf<String, InvitationCode>()

    override fun findByCode(code: String): InvitationCode? {
        return codes[code]
    }

    override fun save(invitationCode: InvitationCode) {
        codes[invitationCode.code] = invitationCode
    }

    fun clear() {
        codes.clear()
    }
}
