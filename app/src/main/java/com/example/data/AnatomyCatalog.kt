package com.example.data

data class QuizQuestion(
    val prompt: LocalizedText,
    val options: List<LocalizedText>,
    val correctIndex: Int,
    val explanation: LocalizedText
)

data class OrganInfo(
    val id: String,
    val name: LocalizedText,
    val system: LocalizedText,
    val location: LocalizedText,
    val everydayFunction: LocalizedText,
    val studentFunction: LocalizedText,
    val howItWorks: LocalizedText,
    val relatedSystems: List<String>,
    val commonConditions: List<String>,
    val warningSigns: List<String>,
    val prevention: List<String>,
    val sources: List<String>,
    val quiz: List<QuizQuestion>
)

object AnatomyCatalog {
    val organs: List<OrganInfo> = listOf(
        OrganInfo(
            id = "brain",
            name = LocalizedText("Brain", "मस्तिष्क (ब्रेन)", "मेंदू"),
            system = LocalizedText("Nervous System", "तंत्रिका तंत्र", "मज्जासंस्था"),
            location = LocalizedText(
                "Protected inside the cranial cavity of the skull",
                "खोपड़ी (क्रेनियल कैविटी) के भीतर सुरक्षित",
                "कवटीच्या आतील पोकळीत सुरक्षित"
            ),
            everydayFunction = LocalizedText(
                "Your body's control center for thinking, memory, movement, balance, speech, and vital automatic functions like breathing.",
                "सोचने, याद रखने, गति, संतुलन, बोलने और सांस लेने जैसे जरूरी कार्यों का मुख्य नियंत्रण केंद्र।",
                "विचार, स्मरणशक्ती, हालचाल, संतुलन, बोलणे आणि श्वासोच्छ्वासासारख्या महत्त्वाच्या क्रियांचे नियंत्रण केंद्र."
            ),
            studentFunction = LocalizedText(
                "Composed of ~86 billion neurons across the cerebrum, cerebellum, and brainstem; integrates sensory input via electrochemical action potentials and coordinates motor output and autonomic homeostasis.",
                "सेरेब्रम, सेरेबेलम और ब्रेनस्टेम में ~86 अरब न्यूरॉन्स होते हैं; यह विद्युत-रासायनिक संकेतों से संवेदी सूचनाओं को संसाधित करता है।",
                "सेरेब्रम, सेरेबेलम आणि ब्रेनस्टेममधील न्यूरॉन्सद्वारे संवेदी माहितीवर प्रक्रिया करून मोटर आणि स्वायत्त नियंत्रण साधते."
            ),
            howItWorks = LocalizedText(
                "Signals travel between brain lobes and the spinal cord through nerve pathways fueled continuously by oxygen-rich blood and glucose.",
                "ऑक्सीजन युक्त रक्त और ग्लूकोज की मदद से संकेत नसों के माध्यम से मस्तिष्क और रीढ़ की हड्डी के बीच चलते हैं।",
                "ऑक्सिजनयुक्त रक्त आणि ग्लुकोजच्या मदतीने मज्जातंतूंद्वारे मेंदू व पाठीच्या कण्यात संदेश पोहोचवले जातात."
            ),
            relatedSystems = listOf("Nervous", "Circulatory", "Endocrine"),
            commonConditions = listOf("Tension headaches", "Migraine", "Concussion", "Stroke (medical emergency)", "Sleep disorders"),
            warningSigns = listOf("Sudden face drooping or arm weakness", "Slurred speech or confusion", "Worst-ever sudden headache", "Loss of consciousness"),
            prevention = listOf("7–9 hours of regular sleep", "Adequate hydration & stress management", "Helmet safety during riding", "Managing blood pressure"),
            sources = listOf("MedlinePlus — Brain & Nervous System", "WHO — Neurological Health", "NHS — Headache & Stroke Guidance"),
            quiz = listOf(
                QuizQuestion(
                    prompt = LocalizedText("Which part of the brain primarily coordinates balance and posture?", "मस्तिष्क का कौन सा भाग मुख्य रूप से संतुलन नियंत्रित करता है?", "मेंदूचा कोणता भाग मुख्यतः संतुलन राखतो?"),
                    options = listOf(
                        LocalizedText("Cerebellum", "सेरेबेलम", "सेरेबेलम"),
                        LocalizedText("Thyroid", "थायराइड", "थायरॉईड"),
                        LocalizedText("Pancreas", "अग्न्याशय", "स्वादुपिंड")
                    ),
                    correctIndex = 0,
                    explanation = LocalizedText("The cerebellum at the back of the skull fine-tunes balance and coordinated movement.", "खोपड़ी के पीछे स्थित सेरेबेलम संतुलन और समन्वय को नियंत्रित करता है।", "मागील बाजूस असलेले सेरेबेलम संतुलन आणि हालचाली नियंत्रित करते.")
                )
            )
        ),
        OrganInfo(
            id = "heart",
            name = LocalizedText("Heart", "हृदय (दिल)", "हृदय"),
            system = LocalizedText("Circulatory System", "रक्त परिसंचरण तंत्र", "रक्ताभिसरण संस्था"),
            location = LocalizedText(
                "Center-left of the chest behind the sternum, nestled between the lungs",
                "छाती के बीच से थोड़ा बाईं ओर, फेफड़ों के बीच",
                "छातीच्या मध्यभागी थोडे डावीकडे, फुफ्फुसांच्या मध्ये"
            ),
            everydayFunction = LocalizedText(
                "A tireless muscular pump that circulates oxygen-rich blood and nutrients to every cell in your body.",
                "एक मजबूत मांसपेशीय पंप जो पूरे शरीर में ऑक्सीजन युक्त रक्त और पोषक तत्व पहुंचाता है।",
                "संपूर्ण शरीरात ऑक्सिजनयुक्त रक्त आणि पोषक तत्वे पोहोचवणारा स्नायूंचा पंप."
            ),
            studentFunction = LocalizedText(
                "Four-chambered organ (right/left atria and ventricles) driving both pulmonary and systemic circuits; paced intrinsically by the sinoatrial (SA) node and supplied by the coronary arteries.",
                "चार कक्षीय अंग (दाएं/बाएं आलिंद और निलय) जो एसए नोड द्वारा नियंत्रित होकर फुफ्फुसीय और दैहिक परिसंचरण चलाता है।",
                "चार कप्प्यांचे अवयव जे एसए नोडद्वारे फुफ्फुसीय आणि दैहिक रक्ताभिसरण चालवते."
            ),
            howItWorks = LocalizedText(
                "The right side sends low-oxygen blood to the lungs; the left side pumps fresh oxygen-rich blood through the aorta to the rest of the body.",
                "दायां भाग अशुद्ध रक्त फेफड़ों में भेजता है; बायां भाग ऑक्सीजन युक्त रक्त महाधमनी द्वारा पूरे शरीर में भेजता है।",
                "उजवी बाजू रक्त फुफ्फुसाकडे पाठवते; डावी बाजू ऑक्सिजनयुक्त रक्त शरीरात पंप करते."
            ),
            relatedSystems = listOf("Circulatory", "Respiratory", "Nervous"),
            commonConditions = listOf("Hypertension", "Arrhythmias", "Coronary artery disease", "Heart failure"),
            warningSigns = listOf("Severe chest pressure or pain spreading to arm/jaw", "Sudden shortness of breath", "Cold sweats with dizziness", "Fainting"),
            prevention = listOf("Regular brisk walking / aerobic exercise", "Low-salt, balanced diet", "Avoid tobacco & manage stress", "Routine blood pressure checks"),
            sources = listOf("ICMR — Cardiovascular Prevention", "WHO — Cardiovascular Diseases", "NHS — Heart Health", "MedlinePlus — Heart"),
            quiz = listOf(
                QuizQuestion(
                    prompt = LocalizedText("How many chambers does the human heart have?", "मानव हृदय में कितने कक्ष (चेंबर) होते हैं?", "मानवी हृदयात किती कप्पे असतात?"),
                    options = listOf(
                        LocalizedText("Two", "दो", "दोन"),
                        LocalizedText("Four", "चार", "चार"),
                        LocalizedText("Six", "छह", "सहा")
                    ),
                    correctIndex = 1,
                    explanation = LocalizedText("The heart has 4 chambers: 2 upper atria and 2 lower ventricles.", "हृदय में 4 कक्ष होते हैं: 2 ऊपरी आलिंद और 2 निचले निलय।", "हृदयात 4 कप्पे असतात: 2 अलिंद आणि 2 निलय.")
                )
            )
        ),
        OrganInfo(
            id = "lungs",
            name = LocalizedText("Lungs", "फेफड़े", "फुफ्फुसे"),
            system = LocalizedText("Respiratory System", "श्वसन तंत्र", "श्वसनसंस्था"),
            location = LocalizedText(
                "Paired spongy organs filling both sides of the ribcage",
                "पसलियों के भीतर छाती के दोनों ओर स्थित",
                "बरगड्यांच्या आत छातीच्या दोन्ही बाजूंना"
            ),
            everydayFunction = LocalizedText(
                "Bring fresh oxygen into the bloodstream when you breathe in and release carbon dioxide when you breathe out.",
                "सांस लेने पर ऑक्सीजन को रक्त में पहुंचाना और सांस छोड़ने पर कार्बन डाइऑक्साइड बाहर निकालना।",
                "श्वास घेताना ऑक्सिजन रक्तात मिसळणे आणि कार्बन डायऑक्साइड बाहेर सोडणे."
            ),
            studentFunction = LocalizedText(
                "Conduct air through the trachea, bronchi, and bronchioles to ~300 million alveoli where passive diffusion exchanges O₂ and CO₂ across the alveolar-capillary membrane.",
                "ट्रेकिया और ब्रोंकाई से होते हुए लगभग 30 करोड़ एल्वियोली तक वायु पहुंचाकर गैस विनिमय करते हैं।",
                "श्वसननलिकेद्वारे सुमारे 30 कोटी वायुकोषांमध्ये ऑक्सिजन आणि कार्बन डायऑक्साइडची देवाणघेवाण करतात."
            ),
            howItWorks = LocalizedText(
                "The diaphragm pulls downward to expand the chest, drawing air in; relaxing it gently pushes air back out.",
                "डायाफ्राम नीचे की ओर खिंचता है जिससे हवा अंदर आती है और शिथिल होने पर बाहर निकलती है।",
                "डायाफ्राम खाली सरकल्यावर हवा आत येते आणि सैल झाल्यावर बाहेर सोडली जाते."
            ),
            relatedSystems = listOf("Respiratory", "Circulatory", "Muscular"),
            commonConditions = listOf("Asthma", "Respiratory infections", "Chronic bronchitis", "Allergic rhinitis"),
            warningSigns = listOf("Severe difficulty breathing or gasping", "Bluish lips or fingertips", "Coughing up blood", "Chest pain while breathing"),
            prevention = listOf("Avoid smoking and indoor smoke", "Mask protection in high-pollution air", "Stay hydrated & practice breathing exercises", "Vaccinations as advised by clinicians"),
            sources = listOf("WHO — Respiratory Health", "ICMR — Air Quality & Lung Awareness", "MedlinePlus — Lungs & Breathing"),
            quiz = listOf(
                QuizQuestion(
                    prompt = LocalizedText("Where does gas exchange occur inside the lungs?", "फेफड़ों में गैस विनिमय कहाँ होता है?", "फुफ्फुसांमध्ये वायूंची देवाणघेवाण कुठे होते?"),
                    options = listOf(
                        LocalizedText("Alveoli", "एल्वियोली (वायुकोष)", "वायुकोष (Alveoli)"),
                        LocalizedText("Esophagus", "ग्रासनली", "अन्ननलिका"),
                        LocalizedText("Sternum", "उरोस्थि", "उरोस्थी")
                    ),
                    correctIndex = 0,
                    explanation = LocalizedText("Tiny air sacs called alveoli transfer oxygen into blood capillaries.", "छोटे वायुकोष (एल्वियोली) ऑक्सीजन को रक्त में पहुंचाते हैं।", "सूक्ष्म वायुकोषांमुळे ऑक्सिजन रक्तात जातो.")
                )
            )
        ),
        OrganInfo(
            id = "liver",
            name = LocalizedText("Liver", "यकृत (लिवर)", "यकृत"),
            system = LocalizedText("Digestive & Metabolic", "पाचन और चयापचय तंत्र", "पचन व चयापचय संस्था"),
            location = LocalizedText(
                "Upper right abdomen, tucked right beneath the diaphragm and lower ribs",
                "पेट के ऊपरी दाएं हिस्से में, पसलियों के ठीक नीचे",
                "पोटाच्या वरच्या उजव्या बाजूला, बरगड्यांच्या खाली"
            ),
            everydayFunction = LocalizedText(
                "Filters blood from digestion, produces bile to break down fats, stores energy, and processes medicines safely.",
                "रक्त को साफ करता है, वसा पचाने के लिए पित्त बनाता है, ऊर्जा संग्रहित करता है और दवाओं को संसाधित करता है।",
                "रक्त शुद्ध करणे, स्निग्ध पदार्थ पचवण्यासाठी पित्त तयार करणे आणि ऊर्जा साठवण्याचे कार्य करते."
            ),
            studentFunction = LocalizedText(
                "Largest internal organ receiving dual blood supply (hepatic artery & portal vein); performs gluconeogenesis, urea cycle detoxification, plasma protein synthesis (albumin), and bile secretion.",
                "यह पोर्टल शिरा और हेपेटिक धमनी से रक्त प्राप्त करता है; डिटॉक्सिफिकेशन, एल्ब्यूमिन संश्लेषण और पित्त उत्पादन करता है।",
                "सर्वात मोठा अंतर्गत अवयव जो चयापचय, विषहरण, प्रथिन संश्लेषण आणि पित्तनिर्मिती करतो."
            ),
            howItWorks = LocalizedText(
                "Blood rich in nutrients travels directly from your intestines to liver lobules for sorting, storage, and filtering.",
                "आंतों से पोषक तत्व युक्त रक्त पहले यकृत में जाकर छनता और संतुलित होता है।",
                "आतड्यांमधून आलेले रक्त यकृतामध्ये गाळले आणि प्रक्रिया केले जाते."
            ),
            relatedSystems = listOf("Digestive", "Circulatory", "Immune"),
            commonConditions = listOf("Fatty liver (MASLD)", "Viral hepatitis", "Elevated liver enzymes (ALT/AST)", "Gallbladder stones nearby"),
            warningSigns = listOf("Yellowing of eyes or skin (jaundice)", "Dark tea-colored urine", "Persistent upper-right abdominal pain", "Severe swelling or confusion"),
            prevention = listOf("Limit or avoid alcohol", "Maintain balanced weight & fiber intake", "Hepatitis vaccination", "Never exceed recommended OTC medicine doses"),
            sources = listOf("MedlinePlus — Liver Diseases", "WHO — Hepatitis Awareness", "NHS — Liver Health"),
            quiz = listOf(
                QuizQuestion(
                    prompt = LocalizedText("Which digestive fluid does the liver produce to help digest fats?", "यकृत वसा पचाने के लिए कौन सा द्रव बनाता है?", "यकृत स्निग्ध पदार्थ पचवण्यासाठी कोणता रस तयार करते?"),
                    options = listOf(
                        LocalizedText("Bile", "पित्त (बाइल)", "पित्त"),
                        LocalizedText("Insulin", "इंसुलिन", "इन्सुलिन"),
                        LocalizedText("Saliva", "लार", "लाळ")
                    ),
                    correctIndex = 0,
                    explanation = LocalizedText("The liver makes bile, which is stored in the gallbladder to emulsify dietary fats.", "यकृत पित्त बनाता है जो वसा के पाचन में मदद करता है।", "यकृत पित्त तयार करते जे स्निग्ध पदार्थ पचवण्यास मदत करते.")
                )
            )
        ),
        OrganInfo(
            id = "stomach",
            name = LocalizedText("Stomach", "आमाशय (पेट)", "जठर"),
            system = LocalizedText("Digestive System", "पाचन तंत्र", "पचनसंस्था"),
            location = LocalizedText(
                "Upper left-center abdomen below the diaphragm",
                "डायाफ्राम के नीचे पेट के ऊपरी बाएं-मध्य हिस्से में",
                "पोटाच्या वरच्या डाव्या-मध्य भागात"
            ),
            everydayFunction = LocalizedText(
                "Holds food after eating, mixes it gently with digestive juices, and breaks it down before passing it to the small intestine.",
                "भोजन को पचाने वाले रसों के साथ मिलाकर नरम बनाता है और छोटी आंत में भेजता है।",
                "अन्न पाचक रसांसोबत मिसळून पुढील पचनासाठी लहान आतड्यात पाठवते."
            ),
            studentFunction = LocalizedText(
                "J-shaped muscular sac lined with gastric mucosa secreting HCl, pepsinogen, mucus, and intrinsic factor (for Vitamin B12 absorption); converts food into semi-liquid chyme.",
                "जे-आकार की मांसपेशीय थैली जो HCl, पेप्सिनोजेन और बलगम स्रावित करके भोजन को काइम में बदलती है।",
                "HCl, पेप्सिनोजेन आणि श्लेष्मा स्रवून अन्नाचे काइममध्ये रूपांतर करणारी स्नायूंची पिशवी."
            ),
            howItWorks = LocalizedText(
                "Three muscular layers churn food smoothly while a protective mucus barrier shields the stomach wall from acid.",
                "तीन मांसपेशीय परतें भोजन को मथती हैं जबकि सुरक्षात्मक बलगम परत दीवार को एसिड से बचाती है।",
                "स्नायूंच्या तीन थरांमुळे अन्न घुसळले जाते आणि श्लेष्माचे आवरण जठराचे रक्षण करते."
            ),
            relatedSystems = listOf("Digestive", "Nervous"),
            commonConditions = listOf("Acidity & acid reflux", "Gastritis", "Peptic ulcer", "Indigestion"),
            warningSigns = listOf("Black tarry stools or vomiting blood", "Severe unrelenting upper belly pain", "Unexplained weight loss", "Persistent difficulty swallowing"),
            prevention = listOf("Regular meal timings", "Avoid lying down right after eating", "Limit very spicy or heavily fried meals", "Stay hydrated & avoid excess NSAIDs without medical advice"),
            sources = listOf("MedlinePlus — Stomach Disorders", "NHS — Indigestion & Reflux"),
            quiz = listOf(
                QuizQuestion(
                    prompt = LocalizedText("What protects the stomach wall from its own digestive acid?", "आमाशय की दीवार को अपने एसिड से क्या बचाता है?", "जठराच्या भिंतीचे स्वतःच्या आम्लापासून रक्षण कोण करते?"),
                    options = listOf(
                        LocalizedText("Protective mucus lining", "सुरक्षात्मक बलगम परत", "सुरक्षात्मक श्लेष्माचा थर"),
                        LocalizedText("Bone cartilage", "हड्डी", "हाड"),
                        LocalizedText("Air pockets", "हवा", "हवा")
                    ),
                    correctIndex = 0,
                    explanation = LocalizedText("Specialized stomach cells secrete a bicarbonate-rich mucus layer.", "विशेष कोशिकाएं बलगम की सुरक्षात्मक परत बनाती हैं।", "विशेष पेशी श्लेष्माचा संरक्षक थर तयार करतात.")
                )
            )
        ),
        OrganInfo(
            id = "kidneys",
            name = LocalizedText("Kidneys", "गुर्दे (किडनी)", "मूत्रपिंडे (किडनी)"),
            system = LocalizedText("Urinary / Renal System", "मूत्र तंत्र", "उत्सर्जन संस्था"),
            location = LocalizedText(
                "Pair of bean-shaped organs toward the lower back on either side of the spine",
                "पीठ के निचले हिस्से में रीढ़ की हड्डी के दोनों ओर",
                "पाठीच्या खालच्या भागात मणक्याच्या दोन्ही बाजूंना"
            ),
            everydayFunction = LocalizedText(
                "Filter waste and extra water from your blood 24/7 to make urine, while balancing minerals and blood pressure.",
                "रक्त से अपशिष्ट और अतिरिक्त पानी छानकर मूत्र बनाते हैं, खनिज और रक्तचाप संतुलित रखते हैं।",
                "रक्तातील टाकाऊ पदार्थ व अतिरिक्त पाणी गाळून मूत्र तयार करतात आणि रक्तदाब संतुलित ठेवतात."
            ),
            studentFunction = LocalizedText(
                "Each kidney holds ~1 million nephrons performing glomerular filtration, tubular reabsorption, and secretion; produces erythropoietin (EPO) and activates Vitamin D.",
                "प्रत्येक किडनी में ~10 लाख नेफ्रॉन होते हैं जो ग्लोमेरुलर फिल्ट्रेशन और पुनरवशोषण करते हैं।",
                "प्रत्येक मूत्रपिंडात ~10 लाख नेफ्रॉन असतात जे गाळण, पुनर्शोषण आणि हार्मोन निर्मिती करतात."
            ),
            howItWorks = LocalizedText(
                "Blood enters tiny coiled filters (nephrons), keeping needed proteins and cells while sending excess salts and urea to the bladder.",
                "सूक्ष्म फिल्टर (नेफ्रॉन) आवश्यक तत्व वापस रखते हैं और अपशिष्ट को मूत्राशय में भेजते हैं।",
                "सूक्ष्म नेफ्रॉन उपयुक्त घटक ठेवून टाकाऊ पदार्थ मूत्राशयाकडे पाठवतात."
            ),
            relatedSystems = listOf("Urinary", "Circulatory", "Endocrine"),
            commonConditions = listOf("Kidney stones", "Urinary tract infection", "Dehydration strain", "Chronic kidney disease"),
            warningSigns = listOf("Severe flank/back pain with fever", "Visible blood in urine", "Markedly reduced urine output", "Swelling in ankles/face"),
            prevention = listOf("Consistent water intake", "Moderate sodium intake", "Monitor blood sugar & blood pressure", "Avoid unprescribed frequent painkillers"),
            sources = listOf("MedlinePlus — Kidneys", "ICMR — Kidney Awareness", "NHS — Kidney Health"),
            quiz = listOf(
                QuizQuestion(
                    prompt = LocalizedText("What are the microscopic filtering units inside the kidneys called?", "गुर्दे के अंदर सूक्ष्म फिल्टरिंग इकाइयों को क्या कहते हैं?", "मूत्रपिंडातील सूक्ष्म गाळणी घटकांना काय म्हणतात?"),
                    options = listOf(
                        LocalizedText("Nephrons", "नेफ्रॉन", "नेफ्रॉन"),
                        LocalizedText("Alveoli", "एल्वियोली", "वायुकोष"),
                        LocalizedText("Neurons", "न्यूरॉन", "मज्जापेशी")
                    ),
                    correctIndex = 0,
                    explanation = LocalizedText("Each kidney contains roughly one million nephrons.", "हर किडनी में लगभग दस लाख नेफ्रॉन होते हैं।", "प्रत्येक मूत्रपिंडात सुमारे दहा लाख नेफ्रॉन असतात.")
                )
            )
        ),
        OrganInfo(
            id = "pancreas",
            name = LocalizedText("Pancreas", "अग्न्याशय (पैंक्रियास)", "स्वादुपिंड"),
            system = LocalizedText("Digestive & Endocrine", "पाचन और अंतःस्रावी तंत्र", "पचन व अंतःस्रावी संस्था"),
            location = LocalizedText(
                "Tucked horizontally behind the stomach across the upper abdomen",
                "पेट के ऊपरी हिस्से में आमाशय के ठीक पीछे",
                "जठराच्या मागे पोटाच्या वरच्या भागात आडवे"
            ),
            everydayFunction = LocalizedText(
                "Helps digest food with enzymes and controls blood sugar levels using hormones like insulin and glucagon.",
                "एंजाइम से पाचन में मदद करता है और इंसुलिन व ग्लूकागन द्वारा रक्त शर्करा को नियंत्रित करता है।",
                "एंझाइम्सद्वारे पचनास मदत करते आणि इन्सुलिनद्वारे रक्तातील साखर नियंत्रित ठेवते."
            ),
            studentFunction = LocalizedText(
                "Dual exocrine (acinar cells secreting amylase, lipase, proteases) and endocrine (Islets of Langerhans beta cells secreting insulin, alpha cells glucagon) gland.",
                "दोहरी ग्रंथि: बहिःस्रावी भाग पाचक एंजाइम और अंतःस्रावी लैंगरहैंस द्वीप इंसुलिन व ग्लूकागन बनाते हैं।",
                "बहिःस्रावी पाचक एंझाइम्स आणि अंतःस्रावी इन्सुलिन/ग्लुकागॉन निर्माण करणारी ग्रंथी."
            ),
            howItWorks = LocalizedText(
                "After meals, glucose rises and the pancreas releases insulin so cells can absorb sugar for energy.",
                "भोजन के बाद रक्त शर्करा बढ़ने पर इंसुलिन निकलता है ताकि कोशिकाएं ऊर्जा के लिए ग्लूकोज ले सकें।",
                "जेवणानंतर साखर वाढल्यास इन्सुलिन स्रवले जाते जे पेशींना ऊर्जा मिळवून देते."
            ),
            relatedSystems = listOf("Endocrine", "Digestive"),
            commonConditions = listOf("Type 2 diabetes awareness", "HbA1c elevation", "Pancreatitis"),
            warningSigns = listOf("Severe upper abdominal pain radiating to back", "Persistent excessive thirst & urination", "Unexplained rapid weight loss"),
            prevention = listOf("Balanced whole-grain & fiber-rich meals", "Daily physical activity", "Healthy sleep routine", "Periodic glucose screening if advised"),
            sources = listOf("ICMR — Diabetes Guidelines", "WHO — Diabetes Fact Sheet", "MedlinePlus — Pancreas"),
            quiz = emptyList()
        ),
        OrganInfo(
            id = "intestines",
            name = LocalizedText("Intestines", "आंतें (छोटी व बड़ी आंत)", "आतडी"),
            system = LocalizedText("Digestive System", "पाचन तंत्र", "पचनसंस्था"),
            location = LocalizedText(
                "Lower abdomen, framed by the large colon around coiled small intestine loops",
                "पेट के निचले हिस्से में बड़ी आंत के भीतर कुंडलित छोटी आंत",
                "पोटाच्या खालच्या भागात मोठ्या आतड्याच्या आत लहान आतडे"
            ),
            everydayFunction = LocalizedText(
                "Absorb nutrients and water from digested food while supporting trillions of beneficial gut microbes.",
                "पचे भोजन से पोषक तत्व व पानी अवशोषित करती हैं और लाभकारी आंत बैक्टीरिया को संतुलित रखती हैं।",
                "पचलेल्या अन्नातून पोषक तत्वे व पाणी शोषून घेतात आणि उपयुक्त सूक्ष्मजीवांना आधार देतात."
            ),
            studentFunction = LocalizedText(
                "Small intestine (duodenum, jejunum, ileum) maximizes absorption via villi and microvilli; large intestine reabsorbs water/electrolytes and ferments fiber via microbiome.",
                "छोटी आंत विलाई द्वारा पोषण अवशोषित करती है; बड़ी आंत पानी व इलेक्ट्रोलाइट अवशोषित करती है।",
                "लहान आतड्यातील विलाई पोषण शोषतात; मोठे आतडे पाणी व क्षार शोषून घेते."
            ),
            howItWorks = LocalizedText(
                "Gentle wave-like muscle contractions (peristalsis) move food forward steadily over many hours.",
                "मांसपेशियों की लहर जैसी गति (पेरिस्टालसिस) भोजन को धीरे-धीरे आगे बढ़ाती है।",
                "स्नायूंच्या लयबद्ध हालचालीमुळे अन्न पुढे सरकते."
            ),
            relatedSystems = listOf("Digestive", "Immune"),
            commonConditions = listOf("Constipation", "Irritable bowel symptoms", "Gastroenteritis", "Food intolerance"),
            warningSigns = listOf("Severe worsening abdominal pain", "Blood in stool", "Persistent vomiting or inability to keep fluids down", "Signs of severe dehydration"),
            prevention = listOf("High-fiber fruits, vegetables & lentils", "Regular hydration & walking", "Food hygiene and clean drinking water"),
            sources = listOf("MedlinePlus — Intestines", "WHO — Gut & Safe Water Guidance"),
            quiz = emptyList()
        ),
        OrganInfo(
            id = "thyroid",
            name = LocalizedText("Thyroid", "थायराइड ग्रंथि", "थायरॉईड ग्रंथी"),
            system = LocalizedText("Endocrine System", "अंतःस्रावी तंत्र", "अंतःस्रावी संस्था"),
            location = LocalizedText(
                "Butterfly-shaped gland at the front base of the neck just below the Adam's apple",
                "गर्दन के आगे के निचले हिस्से में तितली के आकार की ग्रंथि",
                "गळ्याच्या पुढील खालच्या भागात फुलपाखराच्या आकाराची ग्रंथी"
            ),
            everydayFunction = LocalizedText(
                "Sets your body's energy pace (metabolism), affecting heart rate, body warmth, digestion, and fatigue levels.",
                "शरीर की ऊर्जा गति (मेटाबोलिज्म), हृदय गति, तापमान और थकान को संतुलित करती है।",
                "शरीराची चयापचय गती, ऊर्जा, तापमान आणि थकवा नियंत्रित करते."
            ),
            studentFunction = LocalizedText(
                "Synthesizes T3 and T4 hormones under pituitary TSH feedback (HPT axis); regulates basal metabolic rate, protein synthesis, and neural development.",
                "पिट्यूटरी TSH के नियंत्रण में T3 और T4 हार्मोन बनाती है जो बेसल मेटाबोलिक रेट तय करते हैं।",
                "TSH च्या नियंत्रणाखाली T3 आणि T4 हार्मोन तयार करून चयापचय नियंत्रित करते."
            ),
            howItWorks = LocalizedText(
                "The brain's pituitary gland releases TSH to signal the thyroid whenever hormone levels need adjusting.",
                "जब हार्मोन बदलने की जरूरत होती है तो पिट्यूटरी ग्रंथि TSH के माध्यम से संकेत भेजती है।",
                "गरजेनुसार पिट्यूटरी ग्रंथी TSH द्वारे थायरॉईडला संदेश देते."
            ),
            relatedSystems = listOf("Endocrine", "Circulatory", "Nervous"),
            commonConditions = listOf("Hypothyroidism", "Hyperthyroidism", "Thyroid nodules"),
            warningSigns = listOf("Rapid visible swelling in the front neck", "Difficulty breathing or swallowing", "Persistent palpitations or sudden weight changes"),
            prevention = listOf("Adequate iodized salt in diet", "Regular clinical follow-up for persistent fatigue", "Balanced nutrition"),
            sources = listOf("MedlinePlus — Thyroid Diseases", "NHS — Thyroid Conditions"),
            quiz = emptyList()
        ),
        OrganInfo(
            id = "bladder",
            name = LocalizedText("Bladder", "मूत्राशय (ब्लैडर)", "मूत्राशय"),
            system = LocalizedText("Urinary System", "मूत्र तंत्र", "उत्सर्जन संस्था"),
            location = LocalizedText(
                "Lower pelvic cavity behind the pubic bone",
                "पेल्विक क्षेत्र के निचले भाग में",
                "ओटीपोटाच्या खालच्या भागात"
            ),
            everydayFunction = LocalizedText(
                "Temporarily stores urine made by the kidneys until it is comfortable to empty.",
                "गुर्दे द्वारा बनाए गए मूत्र को सुरक्षित रूप से संग्रहित करता है।",
                "मूत्रपिंडाने तयार केलेले मूत्र तात्पुरते साठवून ठेवते."
            ),
            studentFunction = LocalizedText(
                "Expandable muscular organ lined with transitional epithelium (urothelium) and controlled by the detrusor muscle and dual sphincters via autonomic and somatic innervation.",
                "ट्रांजिशनल एपिथेलियम और डेट्रूसर मांसपेशी से बना अंग जो मूत्र संग्रह व विसर्जन नियंत्रित करता है।",
                "स्नायूंची लवचिक पिशवी जी मूत्र साठवण आणि उत्सर्जन नियंत्रित करते."
            ),
            howItWorks = LocalizedText(
                "Stretch sensors signal the brain when the bladder approaches comfortable capacity.",
                "खिंचाव संवेदक भरने पर मस्तिष्क को संकेत भेजते हैं।",
                "मूत्राशय भरल्यावर मज्जातंतू मेंदूला सूचना देतात."
            ),
            relatedSystems = listOf("Urinary", "Nervous"),
            commonConditions = listOf("Urinary tract infection (UTI)", "Overactive bladder"),
            warningSigns = listOf("Pain or burning with fever", "Visible blood in urine", "Sudden inability to pass urine"),
            prevention = listOf("Drink clean water regularly", "Do not hold urine for overly long periods", "Personal hygiene"),
            sources = listOf("NHS — Bladder Health", "MedlinePlus — Bladder Disorders"),
            quiz = emptyList()
        )
    )

    fun findById(id: String?): OrganInfo =
        organs.firstOrNull { it.id == id } ?: organs.first { it.id == "heart" }
}
