package cat.coeli.alertsrepository.domain

class InMemoryAlertRepositoryTest : AlertRepositoryContractTest() {
    override fun newRepository(): AlertRepository = InMemoryAlertRepository()
}
