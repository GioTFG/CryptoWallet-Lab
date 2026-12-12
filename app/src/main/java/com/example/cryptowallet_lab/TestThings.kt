package com.example.cryptowallet_lab

class TestCryptoRepository: CryptoRepository {
    private val cryptos: List<Crypto> = listOf(
        Crypto(
            symbol = "BTC",
            name = "Bitcoin",
            price = 64250.00,
            infoUrl = "https://en.wikipedia.org/wiki/Bitcoin",
            changePercent = -0.02,
            updatedAt = "2026-12-07T15:29:30Z"
        ),
        Crypto(
            "SOL",
            "Solana",
            145.30,
            0.4,
            "https://en.wikipedia.org/wiki/Solana_(blockchain_platform)",
            "2026-12-07T15:29:31Z"
        )
    )

    private val users = listOf(
        User(1, "GinoMaster123", "Gino", "Rossi"),
        User(2, "TheRichestMan", "Asdrubale", "Verdi"),
        User(3, "Blablabla", "Gigi", "D'Agostino"),
    )

    private val tokens = mapOf(
        users[0] to "t0kenD1Pr0v4",
        users[1] to "ciao",
        users[2] to "12345",
    )

    override suspend fun getAllCryptos(): List<Crypto> = cryptos
    override suspend fun getCryptoBySymbol(symbol: String): Crypto? =
        cryptos.firstOrNull { it.symbol.equals(symbol, ignoreCase = true) }

    override suspend fun getSession(username: String, password: String): Session = when (username) {
        "GinoMaster123" -> Session(tokens.getValue(users[0]), users[0])
        "TheRichestMan" -> Session(tokens.getValue(users[1]), users[1])
        "Blablabla" -> Session(tokens.getValue(users[2]), users[2])
        else -> Session("", users[0])
    }

    override suspend fun searchCrypto(query: String): List<Crypto> =
        cryptos.filter { it.name.startsWith(query, ignoreCase = true) }

    override suspend fun getWallet(token: String): Wallet {
        require(token in tokens.values) {"Token not found"}

        return Wallet(
            tokens.entries
                .firstOrNull { (u, t) -> t == token }
                ?.key
                ?: throw (IllegalArgumentException("Token not found")),
            cash = 1024.50,
            holdings = listOf(
                Holding("PRV", "Provola", amount = 10.0, price = 100.0, value = 1000.0),
                Holding("CIA", "Ciao", 2.0, 250.0, 500.0),
                Holding("AAA", "AAACoin", 0.1, 20000.0, 2000.0)
            ),
            totalValue = cryptos.sumOf { it.price },
            netWorth = 1024.50 + cryptos.sumOf { it.price },
            updatedAt = "2026-12-07T15:29:30Z",
        )
    }
}
//
///*
//"BTC":  {"symbol": "BTC",  "name": "Bitcoin",   "price": 64250.00, "info_url": "https://en.wikipedia.org/wiki/Bitcoin"},
//    "ETH":  {"symbol": "ETH",  "name": "Ethereum",  "price": 3120.00,  "info_url": "https://en.wikipedia.org/wiki/Ethereum"},
//    "SOL":  {"symbol": "SOL",  "name": "Solana",    "price": 145.30,   "info_url": "https://en.wikipedia.org/wiki/Solana_(blockchain_platform)"},
//    "ADA":  {"symbol": "ADA",  "name": "Cardano",   "price": 0.45,     "info_url": "https://en.wikipedia.org/wiki/Cardano_(blockchain_platform)"},
//    "XRP":  {"symbol": "XRP",  "name": "XRP",       "price": 0.58,     "info_url": "https://en.wikipedia.org/wiki/Ripple_Labs"},
//    "DOGE": {"symbol": "DOGE", "name": "Dogecoin",  "price": 0.12,     "info_url": "https://en.wikipedia.org/wiki/Dogecoin"},
//    "DOT":  {"symbol": "DOT",  "name": "Polkadot",  "price": 6.80,     "info_url": "https://en.wikipedia.org/wiki/Polkadot_(blockchain_platform)"},
//    "LTC":  {"symbol": "LTC",  "name": "Litecoin",  "price": 82.40,    "info_url": "https://en.wikipedia.org/wiki/Litecoin"},
// */