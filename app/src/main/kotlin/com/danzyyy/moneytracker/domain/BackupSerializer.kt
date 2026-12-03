package com.danzyyy.moneytracker.domain

data class BackupPayload(
    val formatVersion: Int = 4,
    val exportedAtMillis: Long,
    val displayName: String,
    val ledgerSubtitle: String,
    val currencySymbol: String,
    val cycleStartDay: Int,
    val accounts: List<Account>,
    val categories: List<CategoryItem>,
    val transactions: List<TransactionRecord>,
    val goals: List<SavingsGoal>,
    val bills: List<RecurringBill>,
    val debts: List<DebtRecord>,
    val facilities: List<CreditFacility>,
    val creditPlans: List<CreditPlan>,
    val creditPayments: List<CreditPaymentRecord>,
    val billingContacts: List<BillingContact> = emptyList()
)

object BackupSerializer {

    fun encode(payload: BackupPayload): String {
        val sb = StringBuilder(4096)
        sb.append("{\n")
        sb.append("  \"formatVersion\": ").append(payload.formatVersion).append(",\n")
        sb.append("  \"exportedAtMillis\": ").append(payload.exportedAtMillis).append(",\n")
        sb.append("  \"displayName\": ").append(quote(payload.displayName)).append(",\n")
        sb.append("  \"ledgerSubtitle\": ").append(quote(payload.ledgerSubtitle)).append(",\n")
        sb.append("  \"currencySymbol\": ").append(quote(payload.currencySymbol)).append(",\n")
        sb.append("  \"cycleStartDay\": ").append(payload.cycleStartDay).append(",\n")

        sb.append("  \"accounts\": [")
        payload.accounts.forEachIndexed { i, a ->
            if (i > 0) sb.append(",")
            sb.append("\n    {")
                .append("\"id\":").append(quote(a.id)).append(",")
                .append("\"name\":").append(quote(a.name)).append(",")
                .append("\"shortName\":").append(quote(a.shortName)).append(",")
                .append("\"hint\":").append(quote(a.hint)).append(",")
                .append("\"kind\":").append(quote(a.kind.name)).append(",")
                .append("\"balance\":").append(a.balance).append(",")
                .append("\"sortOrder\":").append(a.sortOrder)
                .append("}")
        }
        sb.append(if (payload.accounts.isEmpty()) "],\n" else "\n  ],\n")

        sb.append("  \"categories\": [")
        payload.categories.forEachIndexed { i, c ->
            if (i > 0) sb.append(",")
            sb.append("\n    {")
                .append("\"id\":").append(quote(c.id)).append(",")
                .append("\"name\":").append(quote(c.name)).append(",")
                .append("\"isIncome\":").append(c.isIncome).append(",")
                .append("\"iconKey\":").append(quote(c.iconKey.name)).append(",")
                .append("\"budgetCap\":").append(c.budgetCap).append(",")
                .append("\"sortOrder\":").append(c.sortOrder)
                .append("}")
        }
        sb.append(if (payload.categories.isEmpty()) "],\n" else "\n  ],\n")

        sb.append("  \"transactions\": [")
        payload.transactions.forEachIndexed { i, t ->
            if (i > 0) sb.append(",")
            sb.append("\n    {")
                .append("\"id\":").append(t.id).append(",")
                .append("\"type\":").append(quote(t.type.name)).append(",")
                .append("\"amount\":").append(t.amount).append(",")
                .append("\"categoryId\":").append(quote(t.categoryId)).append(",")
                .append("\"categoryName\":").append(quote(t.categoryName)).append(",")
                .append("\"iconKey\":").append(quote(t.iconKey.name)).append(",")
                .append("\"accountId\":").append(quote(t.accountId)).append(",")
                .append("\"toAccountId\":").append(t.toAccountId?.let { quote(it) } ?: "null").append(",")
                .append("\"title\":").append(quote(t.title)).append(",")
                .append("\"occurredAtMillis\":").append(t.occurredAtMillis).append(",")
                .append("\"isCreditPayment\":").append(t.isCreditPayment)
                .append("}")
        }
        sb.append(if (payload.transactions.isEmpty()) "],\n" else "\n  ],\n")

        sb.append("  \"goals\": [")
        payload.goals.forEachIndexed { i, g ->
            if (i > 0) sb.append(",")
            sb.append("\n    {")
                .append("\"id\":").append(quote(g.id)).append(",")
                .append("\"name\":").append(quote(g.name)).append(",")
                .append("\"savedAmount\":").append(g.savedAmount).append(",")
                .append("\"targetAmount\":").append(g.targetAmount).append(",")
                .append("\"etaLabel\":").append(quote(g.etaLabel))
                .append("}")
        }
        sb.append(if (payload.goals.isEmpty()) "],\n" else "\n  ],\n")

        sb.append("  \"bills\": [")
        payload.bills.forEachIndexed { i, b ->
            if (i > 0) sb.append(",")
            sb.append("\n    {")
                .append("\"id\":").append(quote(b.id)).append(",")
                .append("\"title\":").append(quote(b.title)).append(",")
                .append("\"dueLabel\":").append(quote(b.dueLabel)).append(",")
                .append("\"amount\":").append(b.amount).append(",")
                .append("\"accountId\":").append(quote(b.accountId)).append(",")
                .append("\"paid\":").append(b.paid).append(",")
                .append("\"paymentFacilityId\":").append(quote(b.paymentFacilityId))
                .append("}")
        }
        sb.append(if (payload.bills.isEmpty()) "],\n" else "\n  ],\n")

        sb.append("  \"debts\": [")
        payload.debts.forEachIndexed { i, d ->
            if (i > 0) sb.append(",")
            sb.append("\n    {")
                .append("\"id\":").append(quote(d.id)).append(",")
                .append("\"personName\":").append(quote(d.personName)).append(",")
                .append("\"note\":").append(quote(d.note)).append(",")
                .append("\"isReceivable\":").append(d.isReceivable).append(",")
                .append("\"amount\":").append(d.amount).append(",")
                .append("\"paidAmount\":").append(d.paidAmount).append(",")
                .append("\"dueDateLabel\":").append(quote(d.dueDateLabel)).append(",")
                .append("\"settled\":").append(d.settled)
                .append("}")
        }
        sb.append(if (payload.debts.isEmpty()) "],\n" else "\n  ],\n")

        sb.append("  \"facilities\": [")
        payload.facilities.forEachIndexed { i, f ->
            if (i > 0) sb.append(",")
            sb.append("\n    {")
                .append("\"id\":").append(quote(f.id)).append(",")
                .append("\"name\":").append(quote(f.name)).append(",")
                .append("\"kind\":").append(quote(f.kind.name)).append(",")
                .append("\"creditLimit\":").append(f.creditLimit).append(",")
                .append("\"statementDay\":").append(f.statementDay).append(",")
                .append("\"dueDaysAfterStatement\":").append(f.dueDaysAfterStatement).append(",")
                .append("\"monthlyFee\":").append(f.monthlyFee).append(",")
                .append("\"feeLabel\":").append(quote(f.feeLabel)).append(",")
                .append("\"initialCarryBalance\":").append(f.initialCarryBalance).append(",")
                .append("\"sortOrder\":").append(f.sortOrder)
                .append("}")
        }
        sb.append(if (payload.facilities.isEmpty()) "],\n" else "\n  ],\n")

        sb.append("  \"creditPlans\": [")
        payload.creditPlans.forEachIndexed { i, p ->
            if (i > 0) sb.append(",")
            sb.append("\n    {")
                .append("\"id\":").append(quote(p.id)).append(",")
                .append("\"facilityId\":").append(quote(p.facilityId)).append(",")
                .append("\"kind\":").append(quote(p.kind.name)).append(",")
                .append("\"title\":").append(quote(p.title)).append(",")
                .append("\"principalAmount\":").append(p.principalAmount).append(",")
                .append("\"tenorMonths\":").append(p.tenorMonths).append(",")
                .append("\"interestRateMonthlyPct\":").append(p.interestRateMonthlyPct).append(",")
                .append("\"adminFee\":").append(p.adminFee).append(",")
                .append("\"adminFeeMode\":").append(quote(p.adminFeeMode.name)).append(",")
                .append("\"startYearMonth\":").append(quote(p.startYearMonth)).append(",")
                .append("\"createdAtMillis\":").append(p.createdAtMillis).append(",")
                .append("\"responsiblePerson\":").append(quote(p.responsiblePerson)).append(",")
                .append("\"isPreExisting\":").append(p.isPreExisting).append(",")
                .append("\"startingInstallmentNumber\":").append(p.safeStartInstallment).append(",")
                .append("\"purchaseDateMillis\":").append(p.purchaseDateMillis).append(",")
                .append("\"note\":").append(quote(p.note)).append(",")
                .append("\"fixedMonthlyAmount\":").append(p.fixedMonthlyAmount)
                .append("}")
        }
        sb.append(if (payload.creditPlans.isEmpty()) "],\n" else "\n  ],\n")

        sb.append("  \"creditPayments\": [")
        payload.creditPayments.forEachIndexed { i, pay ->
            if (i > 0) sb.append(",")
            sb.append("\n    {")
                .append("\"id\":").append(pay.id).append(",")
                .append("\"facilityId\":").append(quote(pay.facilityId)).append(",")
                .append("\"cycleYearMonth\":").append(quote(pay.cycleYearMonth)).append(",")
                .append("\"amount\":").append(pay.amount).append(",")
                .append("\"fromAccountId\":").append(quote(pay.fromAccountId)).append(",")
                .append("\"transactionId\":").append(pay.transactionId?.toString() ?: "null").append(",")
                .append("\"paidAtMillis\":").append(pay.paidAtMillis)
                .append("}")
        }
        sb.append(if (payload.creditPayments.isEmpty()) "],\n" else "\n  ],\n")

        sb.append("  \"billingContacts\": [")
        payload.billingContacts.forEachIndexed { i, bc ->
            if (i > 0) sb.append(",")
            sb.append("\n    {")
                .append("\"id\":").append(quote(bc.id)).append(",")
                .append("\"name\":").append(quote(bc.name)).append(",")
                .append("\"phone\":").append(quote(bc.phone)).append(",")
                .append("\"email\":").append(quote(bc.email)).append(",")
                .append("\"note\":").append(quote(bc.note))
                .append("}")
        }
        sb.append(if (payload.billingContacts.isEmpty()) "]\n" else "\n  ]\n")
        sb.append("}")
        return sb.toString()
    }

    @Suppress("UNCHECKED_CAST")
    fun parseJsonObject(jsonText: String): Map<String, Any?> {
        return TinyJsonParser(jsonText).parseValue() as? Map<String, Any?>
            ?: throw IllegalArgumentException("Format JSON tidak valid.")
    }

    @Suppress("UNCHECKED_CAST")
    fun decode(jsonText: String): BackupPayload {
        val root = parseJsonObject(jsonText)
        if (!root.containsKey("formatVersion") || !root.containsKey("accounts") || !root.containsKey("transactions")) {
            throw IllegalArgumentException("File ini bukan backup MoneyTracker yang valid.")
        }

        fun Map<String, Any?>.str(k: String, def: String = ""): String = (this[k] as? String) ?: def
        fun Map<String, Any?>.lng(k: String, def: Long = 0L): Long = (this[k] as? Number)?.toLong() ?: def
        fun Map<String, Any?>.int(k: String, def: Int = 0): Int = (this[k] as? Number)?.toInt() ?: def
        fun Map<String, Any?>.dbl(k: String, def: Double = 0.0): Double = (this[k] as? Number)?.toDouble() ?: def
        fun Map<String, Any?>.bool(k: String, def: Boolean = false): Boolean = (this[k] as? Boolean) ?: def
        fun Map<String, Any?>.objList(k: String): List<Map<String, Any?>> =
            (this[k] as? List<*>)?.mapNotNull { it as? Map<String, Any?> } ?: emptyList()

        return BackupPayload(
            formatVersion = root.int("formatVersion", 3),
            exportedAtMillis = root.lng("exportedAtMillis", System.currentTimeMillis()),
            displayName = root.str("displayName", "Pengguna"),
            ledgerSubtitle = root.str("ledgerSubtitle", "Kas Pribadi"),
            currencySymbol = root.str("currencySymbol", "Rp"),
            cycleStartDay = root.int("cycleStartDay", 1).coerceIn(1, 28),
            accounts = root.objList("accounts").map { m ->
                Account(
                    id = m.str("id"),
                    name = m.str("name"),
                    shortName = m.str("shortName"),
                    hint = m.str("hint"),
                    kind = runCatching { AccountKind.valueOf(m.str("kind")) }.getOrDefault(AccountKind.BANK),
                    balance = m.lng("balance"),
                    sortOrder = m.int("sortOrder")
                )
            }.filter { it.id.isNotEmpty() && it.name.isNotEmpty() },
            categories = root.objList("categories").map { m ->
                CategoryItem(
                    id = m.str("id"),
                    name = m.str("name"),
                    isIncome = m.bool("isIncome"),
                    iconKey = runCatching { CategoryIconKey.valueOf(m.str("iconKey")) }.getOrDefault(CategoryIconKey.LAINNYA),
                    budgetCap = m.lng("budgetCap"),
                    sortOrder = m.int("sortOrder")
                )
            }.filter { it.id.isNotEmpty() && it.name.isNotEmpty() },
            transactions = root.objList("transactions").map { m ->
                TransactionRecord(
                    id = m.lng("id"),
                    type = runCatching { TxType.valueOf(m.str("type")) }.getOrDefault(TxType.EXPENSE),
                    amount = m.lng("amount"),
                    categoryId = m.str("categoryId", "uncat"),
                    categoryName = m.str("categoryName", "Umum"),
                    iconKey = runCatching { CategoryIconKey.valueOf(m.str("iconKey")) }.getOrDefault(CategoryIconKey.LAINNYA),
                    accountId = m.str("accountId"),
                    toAccountId = m["toAccountId"] as? String,
                    title = m.str("title"),
                    occurredAtMillis = m.lng("occurredAtMillis"),
                    isCreditPayment = m.bool("isCreditPayment")
                )
            }.filter { it.amount > 0L },
            goals = root.objList("goals").map { m ->
                SavingsGoal(
                    id = m.str("id"),
                    name = m.str("name"),
                    savedAmount = m.lng("savedAmount"),
                    targetAmount = m.lng("targetAmount"),
                    etaLabel = m.str("etaLabel")
                )
            }.filter { it.id.isNotEmpty() },
            bills = root.objList("bills").map { m ->
                RecurringBill(
                    id = m.str("id"),
                    title = m.str("title"),
                    dueLabel = m.str("dueLabel"),
                    amount = m.lng("amount"),
                    accountId = m.str("accountId"),
                    paid = m.bool("paid"),
                    paymentFacilityId = m.str("paymentFacilityId")
                )
            }.filter { it.id.isNotEmpty() },
            debts = root.objList("debts").map { m ->
                DebtRecord(
                    id = m.str("id"),
                    personName = m.str("personName"),
                    note = m.str("note"),
                    isReceivable = m.bool("isReceivable", true),
                    amount = m.lng("amount"),
                    paidAmount = m.lng("paidAmount"),
                    dueDateLabel = m.str("dueDateLabel"),
                    settled = m.bool("settled")
                )
            }.filter { it.id.isNotEmpty() },
            facilities = root.objList("facilities").map { m ->
                CreditFacility(
                    id = m.str("id"),
                    name = m.str("name"),
                    kind = runCatching { CreditFacilityKind.valueOf(m.str("kind")) }.getOrDefault(CreditFacilityKind.CREDIT_CARD),
                    creditLimit = m.lng("creditLimit"),
                    statementDay = m.int("statementDay", 20).coerceIn(1, 28),
                    dueDaysAfterStatement = m.int("dueDaysAfterStatement", 15).coerceIn(1, 60),
                    monthlyFee = m.lng("monthlyFee"),
                    feeLabel = m.str("feeLabel", "Biaya Tagihan"),
                    initialCarryBalance = m.lng("initialCarryBalance"),
                    sortOrder = m.int("sortOrder")
                )
            }.filter { it.id.isNotEmpty() },
            creditPlans = root.objList("creditPlans").map { m ->
                CreditPlan(
                    id = m.str("id"),
                    facilityId = m.str("facilityId"),
                    kind = runCatching { CreditPlanKind.valueOf(m.str("kind")) }.getOrDefault(CreditPlanKind.CICILAN_BARANG),
                    title = m.str("title"),
                    principalAmount = m.lng("principalAmount"),
                    tenorMonths = m.int("tenorMonths", 1).coerceIn(1, 120),
                    interestRateMonthlyPct = m.dbl("interestRateMonthlyPct"),
                    adminFee = m.lng("adminFee"),
                    adminFeeMode = runCatching { AdminFeeMode.valueOf(m.str("adminFeeMode")) }.getOrDefault(AdminFeeMode.FIRST_BILL),
                    startYearMonth = m.str("startYearMonth"),
                    createdAtMillis = m.lng("createdAtMillis"),
                    responsiblePerson = m.str("responsiblePerson"),
                    isPreExisting = m.bool("isPreExisting", false),
                    startingInstallmentNumber = m.int("startingInstallmentNumber", 1)
                        .coerceIn(1, m.int("tenorMonths", 1).coerceIn(1, 120)),
                    purchaseDateMillis = m.lng("purchaseDateMillis"),
                    note = m.str("note"),
                    fixedMonthlyAmount = m.lng("fixedMonthlyAmount")
                )
            }.filter { it.id.isNotEmpty() },
            creditPayments = root.objList("creditPayments").map { m ->
                CreditPaymentRecord(
                    id = m.lng("id"),
                    facilityId = m.str("facilityId"),
                    cycleYearMonth = m.str("cycleYearMonth"),
                    amount = m.lng("amount"),
                    fromAccountId = m.str("fromAccountId"),
                    transactionId = (m["transactionId"] as? Number)?.toLong(),
                    paidAtMillis = m.lng("paidAtMillis")
                )
            }.filter { it.amount > 0L },
            billingContacts = root.objList("billingContacts").map { m ->
                BillingContact(
                    id = m.str("id"),
                    name = m.str("name"),
                    phone = m.str("phone"),
                    email = m.str("email"),
                    note = m.str("note")
                )
            }.filter { it.id.isNotEmpty() && it.name.isNotEmpty() }
        )
    }

    private fun quote(s: String): String {
        val sb = StringBuilder(s.length + 2)
        sb.append('"')
        for (ch in s) {
            when (ch) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> sb.append(ch)
            }
        }
        sb.append('"')
        return sb.toString()
    }

    private class TinyJsonParser(private val src: String) {
        private var pos = 0

        fun parseValue(): Any? {
            skipWs()
            if (pos >= src.length) throw IllegalArgumentException("JSON terpotong.")
            return when (val c = src[pos]) {
                '{' -> parseObject()
                '[' -> parseArray()
                '"' -> parseString()
                't', 'f' -> parseBoolean()
                'n' -> parseNull()
                '-', in '0'..'9' -> parseNumber()
                else -> throw IllegalArgumentException("Karakter tak terduga '$c' di posisi $pos")
            }
        }

        private fun skipWs() {
            while (pos < src.length && src[pos].isWhitespace()) pos++
        }

        private fun parseObject(): Map<String, Any?> {
            pos++ // '{'
            skipWs()
            val map = LinkedHashMap<String, Any?>()
            if (pos < src.length && src[pos] == '}') {
                pos++
                return map
            }
            while (pos < src.length) {
                skipWs()
                val key = parseString()
                skipWs()
                if (pos >= src.length || src[pos] != ':') throw IllegalArgumentException("':' diharapkan")
                pos++
                val value = parseValue()
                map[key] = value
                skipWs()
                if (pos < src.length && src[pos] == ',') {
                    pos++
                } else if (pos < src.length && src[pos] == '}') {
                    pos++
                    return map
                } else {
                    throw IllegalArgumentException("'}' diharapkan")
                }
            }
            throw IllegalArgumentException("Objek JSON tidak ditutup")
        }

        private fun parseArray(): List<Any?> {
            pos++ // '['
            skipWs()
            val list = ArrayList<Any?>()
            if (pos < src.length && src[pos] == ']') {
                pos++
                return list
            }
            while (pos < src.length) {
                list.add(parseValue())
                skipWs()
                if (pos < src.length && src[pos] == ',') {
                    pos++
                } else if (pos < src.length && src[pos] == ']') {
                    pos++
                    return list
                } else {
                    throw IllegalArgumentException("']' diharapkan")
                }
            }
            throw IllegalArgumentException("Array JSON tidak ditutup")
        }

        private fun parseString(): String {
            if (src[pos] != '"') throw IllegalArgumentException("'\"' diharapkan")
            pos++
            val sb = StringBuilder()
            while (pos < src.length) {
                val c = src[pos++]
                if (c == '"') return sb.toString()
                if (c == '\\' && pos < src.length) {
                    when (val esc = src[pos++]) {
                        '"', '\\', '/' -> sb.append(esc)
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'u' -> {
                            val hex = src.substring(pos, (pos + 4).coerceAtMost(src.length))
                            pos += hex.length
                            sb.append(hex.toInt(16).toChar())
                        }
                        else -> sb.append(esc)
                    }
                } else {
                    sb.append(c)
                }
            }
            throw IllegalArgumentException("String JSON tidak ditutup")
        }

        private fun parseBoolean(): Boolean {
            return if (src.startsWith("true", pos)) {
                pos += 4; true
            } else if (src.startsWith("false", pos)) {
                pos += 5; false
            } else throw IllegalArgumentException("Boolean tidak valid")
        }

        private fun parseNull(): Any? {
            if (src.startsWith("null", pos)) {
                pos += 4; return null
            }
            throw IllegalArgumentException("Null tidak valid")
        }

        private fun parseNumber(): Number {
            val start = pos
            if (src[pos] == '-') pos++
            var isFloat = false
            while (pos < src.length) {
                val c = src[pos]
                if (c in '0'..'9') {
                    pos++
                } else if (c == '.' || c == 'e' || c == 'E' || c == '+') {
                    isFloat = true
                    pos++
                } else {
                    break
                }
            }
            val raw = src.substring(start, pos)
            return if (isFloat) raw.toDouble() else raw.toLong()
        }
    }
}
