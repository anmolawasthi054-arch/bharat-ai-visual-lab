package com.example.engine

import com.example.model.SimId

data class CareerInnovationLink(
    val missionTag: String,
    val orgName: String,
    val titleEn: String,
    val titleHi: String,
    val descEn: String,
    val descHi: String,
    val careerRoleEn: String,
    val careerRoleHi: String
)

enum class OLabsExperiment(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val ncertRef: String,
    val subjectColorHex: Long
) {
    TITRATION("titration", "Titration", "अनुमापन (Titration)", "Class 12 Chem Lab • Acid-Base", 0xFF10B981),
    SALT_ANALYSIS("salt_analysis", "Salt Analysis", "लवण विश्लेषण", "Class 12 Chem Lab • Cations", 0xFFF59E0B),
    SCREW_GAUGE("screw_gauge", "Screw Gauge", "स्क्रू गेज / वर्नियर", "Class 11 Phy Lab • Units", 0xFF38BDF8),
    METRE_BRIDGE("metre_bridge", "Metre Bridge", "मीटर सेतु (Bridge)", "Class 12 Phy Lab • Electricity", 0xFF06B6D4),
    RAY_OPTICS_BENCH("ray_optics_bench", "Optics Bench", "प्रकाशिकी बेंच", "Class 12 Phy Lab • Lenses", 0xFFA78BFA),
    HISTOLOGY_SLIDE("histology_slide", "Histology Slides", "ऊतक विज्ञान स्लाइड", "Class 11/12 Bio Lab • Microscopy", 0xFFFB7185)
}

object CareerInnovationCatalog {
    fun forSimulation(simId: SimId): CareerInnovationLink = when (simId) {
        SimId.PROJECTILE -> CareerInnovationLink(
            missionTag = "ISRO • SpaceTech",
            orgName = "VSSC, Thiruvananthapuram",
            titleEn = "PSLV & Chandrayaan-3 Trajectory",
            titleHi = "PSLV एवं चंद्रयान-3 प्रक्षेपवक्र",
            descEn = "Ballistic & orbital ascent curves use multi-stage projectile kinematics adjusted for drag and Earth's rotation.",
            descHi = "रॉकेट प्रक्षेपण व चंद्रयान-3 की कक्षा प्रक्षेपगति (Projectile Kinematics) व कोण गणना पर आधारित होती है।",
            careerRoleEn = "Aerospace Trajectory Engineer",
            careerRoleHi = "एयरोस्पेस प्रक्षेपवक्र अभियंता"
        )
        SimId.INCLINED_PLANE -> CareerInnovationLink(
            missionTag = "Indian Railways • RDSO",
            orgName = "Konkan Ghat Rail Division",
            titleEn = "Vande Bharat Ghat Braking Systems",
            titleHi = "वंदे भारत घाट ब्रेकिंग सिस्टम",
            descEn = "Friction limits (μs, μk) and mg sinθ govern safe locomotive braking and anti-slip traction on steep mountain gradients.",
            descHi = "घर्षण गुणांक और mg sinθ पहाड़ी ढलानों पर रेल के सुरक्षित ब्रेकिंग व ट्रैक्शन को नियंत्रित करते हैं।",
            careerRoleEn = "Mechatronics & Rail Safety Engineer",
            careerRoleHi = "मेकाट्रॉनिक्स व रेल सुरक्षा अभियंता"
        )
        SimId.PULLEY_SYSTEM -> CareerInnovationLink(
            missionTag = "NDMA • InfraTech",
            orgName = "Border Roads Organisation (BRO)",
            titleEn = "Heavy Himalayan Bridge Cranes",
            titleHi = "हिमालयी पुल निर्माण क्रेन",
            descEn = "Multi-pulley tension calculations ensure safe lifting of steel girders at high altitudes like Chenab Rail Bridge.",
            descHi = "पुली तनाव सूत्र चिनाब जैसे ऊँचे पुलों में भारी स्टील गर्डर को सुरक्षित उठाने में प्रयुक्त होते हैं।",
            careerRoleEn = "Structural & Mechanical Engineer",
            careerRoleHi = "संरचनात्मक एवं यांत्रिक अभियंता"
        )
        SimId.ELECTRIC_DIPOLE -> CareerInnovationLink(
            missionTag = "ISRO • Comms",
            orgName = "SAC, Ahmedabad",
            titleEn = "NavIC Satellite Dipole Antennas",
            titleHi = "NavIC उपग्रह द्विध्रुव एंटीना",
            descEn = "Oscillating electric dipoles radiate and receive L-band positioning signals powering India's indigenous GPS (NavIC).",
            descHi = "दोलनी विद्युत द्विध्रुव भारत के स्वदेशी NavIC उपग्रह सिग्नल भेजने व प्राप्त करने में उपयोग होते हैं।",
            careerRoleEn = "RF & Antenna Systems Engineer",
            careerRoleHi = "आरएफ व एंटीना प्रणाली अभियंता"
        )
        SimId.MONKEY_ROPE -> CareerInnovationLink(
            missionTag = "DRDO • RescueTech",
            orgName = "DIBER & Mountain Rescue Corps",
            titleEn = "Tactical Rope-Winch Safety Limits",
            titleHi = "बचाव रस्सी-विंच सुरक्षा सीमाएँ",
            descEn = "Peak dynamic tension T = m(g + a) sets cable safety ratings for helicopter airlift and Siachen rescue winches.",
            descHi = "गतिशील तनाव T = m(g + a) हेलीकॉप्टर रेस्क्यू व सियाचिन बचाव विंच केबल की सुरक्षा सीमा तय करता है।",
            careerRoleEn = "Defense Systems Safety Specialist",
            careerRoleHi = "रक्षा प्रणाली सुरक्षा विशेषज्ञ"
        )
        SimId.ROTATING_DISC -> CareerInnovationLink(
            missionTag = "Automotive • Make in India",
            orgName = "ARAI Pune & EV R&D Labs",
            titleEn = "Centrifugal EV Cornering & Flywheels",
            titleHi = "ईवी कॉर्नरिंग व फ्लाईव्हील ऊर्जा",
            descEn = "μg ≥ ω²r determines safe highway curve speeds and stabilizes high-speed regenerative braking flywheels.",
            descHi = "μg ≥ ω²r हाईवे मोड़ पर सुरक्षित गति और ईवी फ्लाईव्हील स्थिरता का निर्धारण करता है।",
            careerRoleEn = "Vehicle Dynamics Engineer",
            careerRoleHi = "वाहन गतिकी (Dynamics) अभियंता"
        )
        SimId.RAY_OPTICS_3D -> CareerInnovationLink(
            missionTag = "ISRO • Optics",
            orgName = "LEOS, Bengaluru",
            titleEn = "Cartosat High-Res Satellite Lenses",
            titleHi = "कार्टोसैट उच्च-रिज़ॉल्यूशन लेंस",
            descEn = "Lens maker's and thin-lens equations design ultra-sharp Earth-observation cameras mapping crops and floods.",
            descHi = "लेंस सूत्र भारत के कृषि व आपदा मानचित्रण उपग्रह कैमरों की सटीक फोकस दूरी तय करते हैं।",
            careerRoleEn = "Optical & Photonics Engineer",
            careerRoleHi = "ऑप्टिकल व फोटोनिक्स अभियंता"
        )
        SimId.SN2_MECHANISM -> CareerInnovationLink(
            missionTag = "Indian Pharma • CSIR",
            orgName = "CSIR-CDRI, Lucknow",
            titleEn = "Stereospecific API Drug Manufacturing",
            titleHi = "सटीक औषधि (API) संश्लेषण",
            descEn = "Backside SN2 inversion lets Indian pharma companies synthesize pure single-enantiomer medicines at scale.",
            descHi = "SN2 प्रतिलोमन (Inversion) से भारतीय फार्मा कंपनियाँ शुद्ध सक्रिय दवा अणु (API) बनाती हैं।",
            careerRoleEn = "Medicinal Process Chemist",
            careerRoleHi = "औषधीय प्रक्रिया रसायनज्ञ"
        )
        SimId.VSEPR_SHAPES -> CareerInnovationLink(
            missionTag = "CSIR • Materials",
            orgName = "NCL Pune & Semiconductor Mission",
            titleEn = "Nanocatalyst & Chip Precursor Design",
            titleHi = "नैनो-उत्प्रेरक व चिप गैस डिज़ाइन",
            descEn = "3D molecular geometry predicts dipole moments and reactivity of volatile precursors used in silicon wafer fabs.",
            descHi = "3D अणु ज्यामिति सिलिकॉन वेफर और ग्रीन हाइड्रोजन उत्प्रेरकों की क्रियाशीलता तय करती है।",
            careerRoleEn = "Computational Materials Scientist",
            careerRoleHi = "कम्प्यूटेशनल सामग्री वैज्ञानिक"
        )
        SimId.PRECIPITATE_LAB -> CareerInnovationLink(
            missionTag = "Jal Jeevan • CPCB",
            orgName = "Central Pollution Control Board",
            titleEn = "Heavy Metal Water Quality Testing",
            titleHi = "पेयजल भारी धातु परीक्षण",
            descEn = "Selective cation precipitation identifies lead, copper, and iron contamination in rural drinking water audits.",
            descHi = "अवक्षेप रंग परीक्षण से ग्रामीण पेयजल में सीसा (Pb), कॉपर और आयरन की अशुद्धि पकड़ी जाती है।",
            careerRoleEn = "Environmental Analytical Chemist",
            careerRoleHi = "पर्यावरण विश्लेषणात्मक रसायनज्ञ"
        )
        SimId.CHIRAL_RS -> CareerInnovationLink(
            missionTag = "CDSCO • Pharma Safety",
            orgName = "Hyderabad Pharma City",
            titleEn = "Enantiomer Purity & Drug Safety",
            titleHi = "कायरल शुद्धता व दवा सुरक्षा",
            descEn = "Distinguishing R vs S isomers prevents toxic mirror-image side effects—mandatory for WHO-GMP drug approval.",
            descHi = "R व S समावयवियों की पहचान दवा के दुष्प्रभाव रोकने हेतु WHO-GMP मानकों में अनिवार्य है।",
            careerRoleEn = "Pharmaceutical Quality Scientist",
            careerRoleHi = "फार्मा गुणवत्ता वैज्ञानिक"
        )
        SimId.CRYSTAL_FIELD -> CareerInnovationLink(
            missionTag = "DRDO • Quantum",
            orgName = "DMRL Hyderabad & National Quantum Mission",
            titleEn = "MRI Contrast Agents & Stealth Pigments",
            titleHi = "MRI कंट्रास्ट एजेंट व रडार पिगमेंट",
            descEn = "d-orbital splitting energy (Δo) controls magnetic spin states for Gadolinium MRI dyes and defense coatings.",
            descHi = "क्रिस्टल क्षेत्र विपाटन (Δo) MRI जांच रंगों और रक्षा कोटिंग्स के चुंबकीय गुण निर्धारित करता है।",
            careerRoleEn = "Inorganic & Quantum Materials Scientist",
            careerRoleHi = "अकार्बनिक व क्वांटम वैज्ञानिक"
        )
        SimId.DNA_HELIX -> CareerInnovationLink(
            missionTag = "DBT • Genome India",
            orgName = "CSIR-IGIB, New Delhi",
            titleEn = "mRNA Vaccines & Precision Genomics",
            titleHi = "mRNA वैक्सीन व जीनोम इंडिया",
            descEn = "GC-content thermal stability guides PCR primer design and indigenous COVID/disease diagnostics across India.",
            descHi = "GC प्रतिशत व बेस-पेयरिंग भारत में PCR किट और स्वदेशी mRNA वैक्सीन डिज़ाइन का आधार हैं।",
            careerRoleEn = "Genomics & Bio-Informatics Scientist",
            careerRoleHi = "जीनोमिक्स व बायोइन्फॉर्मेटिक्स वैज्ञानिक"
        )
        SimId.ENZYME_DOCKING -> CareerInnovationLink(
            missionTag = "Biopharma • Atmanirbhar",
            orgName = "Serum Institute & Bharat Biotech",
            titleEn = "Structure-Based Drug Discovery",
            titleHi = "एंज़ाइम-डॉकिंग दवा खोज",
            descEn = "Km and Vmax enzyme kinetics screen antiviral inhibitors that block pathogen proteins with minimal human toxicity.",
            descHi = "एंज़ाइम काइनेटिक्स (Km, Vmax) से वायरस को रोकने वाली सटीक दवाओं की पहचान होती है।",
            careerRoleEn = "Drug Discovery Biochemist",
            careerRoleHi = "औषधि खोज जैव-रसायनज्ञ"
        )
        SimId.CARDIAC_CYCLE -> CareerInnovationLink(
            missionTag = "AIIMS • MedTech",
            orgName = "SCTIMST, Thiruvananthapuram",
            titleEn = "Indigenous Heart Valves & ECG AI",
            titleHi = "स्वदेशी हृदय वाल्व व ECG AI",
            descEn = "Wiggers cycle pressure timing powers India's low-cost Chitra heart valves and portable rural ECG monitors.",
            descHi = "हृदय चक्र दाब व समय पर भारत के स्वदेशी चित्रा हृदय वाल्व व पोर्टेबल ECG उपकरण कार्य करते हैं।",
            careerRoleEn = "Biomedical Device Engineer",
            careerRoleHi = "बायोमेडिकल उपकरण अभियंता"
        )
        SimId.SLIDING_FILAMENT -> CareerInnovationLink(
            missionTag = "SAI • Sports & Rehab",
            orgName = "IIT Madras RehabBio & SAI",
            titleEn = "Bionic Prosthetics & Athlete Recovery",
            titleHi = "बायोनिक कृत्रिम अंग व खेल विज्ञान",
            descEn = "Actin-myosin Ca²⁺ coupling guides EMG-controlled bionic arms and Olympic-level muscle fatigue diagnostics.",
            descHi = "एक्टिन-मायोसिन संकुचन EMG नियंत्रित कृत्रिम हाथों व एथलीट फिटनेस विश्लेषण का आधार है।",
            careerRoleEn = "Rehabilitation Biomechanics Expert",
            careerRoleHi = "बायोमैकेनिक्स विशेषज्ञ"
        )
        SimId.LAC_OPERON -> CareerInnovationLink(
            missionTag = "DBT • Synthetic Biology",
            orgName = "ICGEB, New Delhi",
            titleEn = "Biosensors & Insulin Bio-Factories",
            titleHi = "बायोसेंसर व इंसुलिन निर्माण",
            descEn = "Inducible gene switches act as biological circuits to brew affordable insulin and detect waterborne toxins.",
            descHi = "जीन स्विच (Operon) सस्ते इंसुलिन निर्माण व जैव-सेंसर बनाने की आधुनिक तकनीक हैं।",
            careerRoleEn = "Synthetic Biologist",
            careerRoleHi = "सिंथेटिक जीवविज्ञानी"
        )
        SimId.NEPHRON_COUNTER -> CareerInnovationLink(
            missionTag = "ICMR • Public Health",
            orgName = "AIIMS Nephrology & MedTech Startups",
            titleEn = "Portable Dialysis & Hydration Monitors",
            titleHi = "पोर्टेबल डायलिसिस तकनीक",
            descEn = "Counter-current osmolarity multiplication guides membrane design for affordable home hemodialysis machines.",
            descHi = "प्रति-प्रवाह (Counter-Current) सांद्रता प्रवणता सस्ती पोर्टेबल डायलिसिस मशीनों का सिद्धांत है।",
            careerRoleEn = "Clinical Biomedical Specialist",
            careerRoleHi = "क्लीनिकल बायोमेडिकल विशेषज्ञ"
        )
        SimId.CALC_SURFACE_3D -> CareerInnovationLink(
            missionTag = "ISRO • Fluid & Aero CFD",
            orgName = "NAL Bengaluru & IIT R&D",
            titleEn = "Cryogenic Tank Volume & Wing Optimization",
            titleHi = "क्रायोजेनिक टैंक आयतन व विंग डिज़ाइन",
            descEn = "Volumes of revolution and surface gradients optimize fuel tanks for GSLV rockets and wind-turbine blades.",
            descHi = "परिक्रमण आयतन व ढाल GSLV रॉकेट ईंधन टैंक और पवन टरबाइन ब्लेड की डिज़ाइन में प्रयुक्त होते हैं।",
            careerRoleEn = "Computational Fluid Scientist",
            careerRoleHi = "कम्प्यूटेशनल फ्लूइड वैज्ञानिक"
        )
        SimId.VECTOR_PLANES_3D -> CareerInnovationLink(
            missionTag = "Bhashini / GIS • ISRO",
            orgName = "NRSC Hyderabad & Survey of India",
            titleEn = "3D LiDAR Mapping & Robot Vision",
            titleHi = "3D LiDAR मानचित्रण व रोबोटिक्स",
            descEn = "Plane intersections and normal cross products power autonomous drone navigation and national digital twin maps.",
            descHi = "समतल प्रतिच्छेदन व अभिलंब सदिश ड्रोन नेविगेशन और डिजिटल इंडिया 3D मैपिंग का आधार हैं।",
            careerRoleEn = "Robotics & Computer Vision Engineer",
            careerRoleHi = "रोबोटिक्स व विज़न अभियंता"
        )
        SimId.CONIC_LOCUS_3D -> CareerInnovationLink(
            missionTag = "ISRO • Deep Space",
            orgName = "ISTRAC Bengaluru (Aditya-L1)",
            titleEn = "Elliptical & Hyperbolic Space Orbits",
            titleHi = "अंतरिक्ष उपग्रह व हाइपरबोलिक कक्षएँ",
            descEn = "Every spacecraft follows a conic section — e<1 for Moon/Mars capture, e>1 for interplanetary escape slingshots.",
            descHi = "हर उपग्रह शांकव पथ पर चलता है — e<1 पर कक्षीय चक्कर और e>1 पर अंतरिक्ष पलायन पथ।",
            careerRoleEn = "Astrodynamics Mission Analyst",
            careerRoleHi = "खगोल-गतिकी मिशन विश्लेषक"
        )
        SimId.COMPLEX_ARGAND_3D -> CareerInnovationLink(
            missionTag = "5G / 6G • C-DOT",
            orgName = "IIT Madras & Bharat 6G Alliance",
            titleEn = "Signal Phase Rotation & Quantum Gates",
            titleHi = "6G सिग्नल फ़ेज़ व क्वांटम गेट्स",
            descEn = "Complex Argand rotations e^(iθ) encode radio waves in 5G/6G towers and represent qubit states in quantum computers.",
            descHi = "सम्मिश्र घूर्णन e^(iθ) भारत के 5G/6G टावर सिग्नल और क्वांटम कंप्यूटर बिट्स का मूल गणित है।",
            careerRoleEn = "DSP & Quantum Computing Engineer",
            careerRoleHi = "डीएसपी व क्वांटम कंप्यूटर अभियंता"
        )
        SimId.ROLLING_SLIPPING_3D -> CareerInnovationLink(
            missionTag = "ISRO • Pragyan Rover",
            orgName = "URSC Bengaluru",
            titleEn = "Lunar Regolith Anti-Slip Wheel Control",
            titleHi = "प्रज्ञान रोवर पहिया ट्रैक्शन नियंत्रण",
            descEn = "Controlling slip (v vs ωR) prevents Moon and Mars rover wheels from digging into soft lunar dust.",
            descHi = "फिसलन (v बनाम ωR) पर नियंत्रण प्रज्ञान रोवर के पहियों को चंद्र धूल में फँसने से बचाता है।",
            careerRoleEn = "Planetary Mobility Engineer",
            careerRoleHi = "अंतरिक्ष रोवर गतिशीलता अभियंता"
        )
        SimId.NEWMAN_CONFORMERS_3D -> CareerInnovationLink(
            missionTag = "Indian Pharma • DBT",
            orgName = "NIPER Mohali & CSIR-IICT",
            titleEn = "Molecular Docking & Flexible Drug Design",
            titleHi = "लचीली दवा अणु संरचना डिज़ाइन",
            descEn = "Low-energy staggered conformations govern how drug molecules bend to fit snugly inside viral protein pockets.",
            descHi = "न्यूनतम ऊर्जा संरूपण तय करता है कि दवा अणु मानव शरीर में प्रोटीन से कितनी सटीकता से जुड़ेगा।",
            careerRoleEn = "Cheminformatics & Drug Architect",
            careerRoleHi = "केमोइन्फॉर्मेटिक्स वैज्ञानिक"
        )
    }

    fun forExperiment(exp: OLabsExperiment): CareerInnovationLink = when (exp) {
        OLabsExperiment.TITRATION -> CareerInnovationLink(
            missionTag = "FSSAI • Food Safety",
            orgName = "National Food Testing Labs",
            titleEn = "Acid/Adulteration Quality Audit",
            titleHi = "खाद्य शुद्धता व अम्लता जाँच",
            descEn = "Precision volumetric titration detects acidity in dairy, vitamin C levels, and industrial effluent neutrality.",
            descHi = "सटीक अनुमापन (Titration) दूध, दवा व पेयजल की शुद्धता और अम्लता जांचने में अनिवार्य है।",
            careerRoleEn = "Quality Control Analyst",
            careerRoleHi = "गुणवत्ता नियंत्रण विश्लेषक"
        )
        OLabsExperiment.SALT_ANALYSIS -> forSimulation(SimId.PRECIPITATE_LAB)
        OLabsExperiment.SCREW_GAUGE -> CareerInnovationLink(
            missionTag = "ISRO • Precision Mfg",
            orgName = "HAL & Bharat Dynamics Ltd",
            titleEn = "Micron-Tolerance Turbine Blades",
            titleHi = "माइक्रॉन-सटीक टरबाइन ब्लेड",
            descEn = "Zero-error micrometer calibration prevents catastrophic fatigue cracks in jet engines and cryogenic valves.",
            descHi = "शून्य त्रुटि मापन विमान इंजन व क्रायोजेनिक वाल्वों को खराबी से सुरक्षित रखता है।",
            careerRoleEn = "Metrology & QA Engineer",
            careerRoleHi = "मापिकी व गुणवत्ता अभियंता"
        )
        OLabsExperiment.METRE_BRIDGE -> CareerInnovationLink(
            missionTag = "ISRO • Avionics",
            orgName = "ISAC Bengaluru",
            titleEn = "Cryogenic Thermal Sensor Bridges",
            titleHi = "क्रायोजेनिक ताप सेंसर सेतु",
            descEn = "Balanced Wheatstone bridges measure sub-ohm resistance shifts inside satellite thermal-control sensors.",
            descHi = "संतुलित व्हीटस्टोन सेतु उपग्रहों में सूक्ष्म प्रतिरोध व तापमान परिवर्तन मापता है।",
            careerRoleEn = "Instrumentation Engineer",
            careerRoleHi = "इंस्ट्रूमेंटेशन अभियंता"
        )
        OLabsExperiment.RAY_OPTICS_BENCH -> forSimulation(SimId.RAY_OPTICS_3D)
        OLabsExperiment.HISTOLOGY_SLIDE -> CareerInnovationLink(
            missionTag = "ICMR • Digital Pathology",
            orgName = "Tata Memorial Centre, Mumbai",
            titleEn = "AI Cancer Biopsy Slide Diagnostics",
            titleHi = "AI कैंसर बायोप्सी स्लाइड निदान",
            descEn = "Proper oil-immersion focusing and staining protocols yield sharp cytology slides for early tumor detection.",
            descHi = "सही माइक्रोस्कोप फोकसिंग और स्टेनिंग से कैंसर व कोशिकीय रोगों की शुरुआती पहचान होती है।",
            careerRoleEn = "Pathology & Diagnostics Researcher",
            careerRoleHi = "पैथोलॉजी व निदान शोधकर्ता"
        )
    }
}
