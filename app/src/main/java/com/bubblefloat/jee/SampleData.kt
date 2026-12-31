package com.bubblefloat.jee

object SampleData {

    val questions = listOf(
        Question(
            id = "P-CE-2022-01",
            subject = "Physics",
            chapter = "Current Electricity",
            year = 2022,
            prompt = "A wire of resistance R is uniformly stretched so that its length becomes double. The new resistance of the wire is:",
            options = listOf("2R", "4R", "R/2", "R/4"),
            correctIndex = 1,
            hint1Formula = "R = ρL/A — resistance depends on length L and cross-section area A.",
            hint2FirstStep = "Volume is conserved on stretching: A′L′ = AL. With L′ = 2L, the area becomes A′ = A/2.",
            solutionStandard = "R = ρL/A. After stretching, L′ = 2L and volume conservation gives A′L′ = AL ⇒ A′ = A/2. " +
                    "So R′ = ρ(2L)/(A/2) = 4·(ρL/A) = 4R.",
            solutionShortcut = "For a fixed volume of wire, R ∝ L². Doubling the length multiplies resistance by 2² = 4 ⇒ R′ = 4R.",
        ),
        Question(
            id = "C-CB-2023-01",
            subject = "Chemistry",
            chapter = "Chemical Bonding",
            year = 2023,
            prompt = "Which of the following species has the highest bond order?",
            options = listOf("O₂", "O₂⁺", "O₂⁻", "O₂²⁻"),
            correctIndex = 1,
            hint1Formula = "Bond order = (N_b − N_a)/2, where N_b and N_a are the electrons in bonding and antibonding molecular orbitals.",
            hint2FirstStep = "O₂ has 16 electrons and bond order 2. Removing one electron from O₂ comes out of the π* antibonding orbital.",
            solutionStandard = "O₂: BO = (10 − 6)/2 = 2. O₂⁺ loses one π* electron: BO = (10 − 5)/2 = 2.5. " +
                    "O₂⁻: (10 − 7)/2 = 1.5; O₂²⁻: (10 − 8)/2 = 1. Highest bond order = O₂⁺.",
            solutionShortcut = "Electrons are always removed from the highest-energy (antibonding) MO, so fewer electrons ⇒ higher bond order: " +
                    "O₂⁺ (2.5) > O₂ (2) > O₂⁻ (1.5) > O₂²⁻ (1).",
        ),
        Question(
            id = "C-ST-2022-01",
            subject = "Chemistry",
            chapter = "Stoichiometry",
            year = 2022,
            prompt = "In acidic medium, the number of moles of KMnO₄ required to oxidise one mole of oxalate ion (C₂O₄²⁻) is:",
            options = listOf("1/5", "1/2", "2/5", "1"),
            correctIndex = 2,
            hint1Formula = "MnO₄⁻ + 8H⁺ + 5e⁻ → Mn²⁺ + 4H₂O (Mn goes +7 → +2, gaining 5 electrons).",
            hint2FirstStep = "C₂O₄²⁻ → 2CO₂ + 2e⁻: each oxalate ion loses 2 electrons.",
            solutionStandard = "Electron balance: n(MnO₄⁻) × 5 = n(oxalate) × 2 ⇒ n(MnO₄⁻) = 2/5 per mole of oxalate. " +
                    "(Balanced: 2MnO₄⁻ + 5C₂O₄²⁻ + 16H⁺ → 2Mn²⁺ + 10CO₂ + 8H₂O.)",
            solutionShortcut = "Equivalents must match: n-factor of MnO₄⁻ = 5, of oxalate = 2 ⇒ moles ratio = 2/5 = 0.4.",
        ),
        Question(
            id = "M-QE-2021-01",
            subject = "Maths",
            chapter = "Quadratic Equations",
            year = 2021,
            prompt = "If the difference of the roots of x² − 5x + k = 0 is 1, then k equals:",
            options = listOf("4", "5", "6", "8"),
            correctIndex = 2,
            hint1Formula = "For ax² + bx + c = 0: sum α + β = −b/a, product αβ = c/a, and (α − β)² = (α + β)² − 4αβ.",
            hint2FirstStep = "Here α + β = 5 and αβ = k, so (α − β)² = 25 − 4k.",
            solutionStandard = "(α − β)² = 25 − 4k and |α − β| = 1 ⇒ 25 − 4k = 1 ⇒ k = 6. " +
                    "Check: x² − 5x + 6 = (x − 2)(x − 3); roots 3 and 2 differ by 1. ✓",
            solutionShortcut = "(α − β)² = S² − 4P ⇒ 1 = 25 − 4k ⇒ k = 6 — no need to find the roots.",
        ),
        Question(
            id = "P-CS-2019-01",
            subject = "Physics",
            chapter = "Communication Systems",
            year = 2019,
            isOutOfSyllabus = true,
            prompt = "For an AM wave with modulation index μ = 1, the maximum efficiency of transmission is:",
            options = listOf("50%", "25%", "66.7%", "33.3%"),
            correctIndex = 3,
            hint1Formula = "η = P(sidebands) / P(total), where total power P_t = P_c(1 + μ²/2).",
            hint2FirstStep = "Sideband power = P_c·μ²/2. Substitute μ = 1.",
            solutionStandard = "P_sb = P_c·μ²/2 = P_c/2 and P_t = P_c(1 + 1/2) = 3P_c/2. " +
                    "η = (P_c/2)/(3P_c/2) = 1/3 ≈ 33.3%.",
            solutionShortcut = "For μ = 1: η = μ²/(2 + μ²) = 1/3 ≈ 33.3% — memorise the formula, skip the derivation.",
        ),
    )
}
