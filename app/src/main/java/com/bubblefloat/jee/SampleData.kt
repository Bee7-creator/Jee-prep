package com.bubblefloat.jee

object SampleData {

    // Tiny offline fallback — used ONLY if assets/questions_jee.json is missing or unreadable.
    val fallbackQuestions = listOf(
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
    )
}
