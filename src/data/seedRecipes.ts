import { Recipe } from '@/types';

export const SEED_RECIPES: Recipe[] = [
  {
    id: 'chicken-adobo',
    dishName: 'Chicken Adobo',
    description:
      'A savory Filipino classic braised with soy sauce, vinegar, garlic and bay leaves.',
    category: 'Filipino Ulam',
    tags: ['Filipino Ulam', 'Chicken', 'Rice Meals'],
    difficulty: 'Easy',
    preparationTime: 10,
    cookingTime: 30,
    servings: 4,
    estimatedCostPHP: 228,
    imageKey: 'adobo',
    ingredients: [
      { name: 'Chicken', quantity: 500, unit: 'g', estimatedCostPHP: 150 },
      { name: 'Soy sauce', quantity: 0.5, unit: 'cup', estimatedCostPHP: 18 },
      { name: 'Vinegar', quantity: 0.25, unit: 'cup', estimatedCostPHP: 9 },
      { name: 'Water', quantity: 1, unit: 'cup', estimatedCostPHP: 0 },
      { name: 'Garlic', quantity: 5, unit: 'cloves', estimatedCostPHP: 12 },
      { name: 'Bay leaves', quantity: 2, unit: 'leaves', estimatedCostPHP: 5 },
      { name: 'Peppercorns', quantity: 1, unit: 'tsp', estimatedCostPHP: 8 },
      { name: 'Cooking oil', quantity: 1, unit: 'tbsp', estimatedCostPHP: 6 },
      { name: 'Rice to serve', quantity: 2, unit: 'cups', estimatedCostPHP: 20 },
    ],
    instructions: [
      {
        step: 1,
        title: 'Marinate the chicken',
        description:
          'Mix chicken, soy sauce, and crushed garlic in a bowl. Let sit for 10 minutes.',
        durationMinutes: 10,
        tip: 'Read the next step before you continue.',
      },
      {
        step: 2,
        title: 'Brown the chicken',
        description:
          'Lift the chicken from the marinade and sear in a little oil. Reserve the marinade.',
        durationMinutes: 6,
        tip: 'Pat the chicken lightly so it browns nicely without splattering.',
      },
      {
        step: 3,
        title: 'Simmer the adobo',
        description:
          'Add the marinade, vinegar, water, bay leaves and peppercorns. Simmer until chicken reaches 74°C / 165°F.',
        durationMinutes: 18,
        tip: 'Let the vinegar boil uncovered for 2 minutes before stirring to mellow the tang.',
      },
      {
        step: 4,
        title: 'Finish and serve',
        description:
          'Reduce the sauce to taste and serve with hot rice.',
        durationMinutes: 5,
        tip: 'Taste the sauce and add a splash of water if it reduces too quickly.',
      },
    ],
    substitutions: [
      {
        original: 'Soy sauce',
        substitute: 'tamari',
        explanation:
          'Use the same volume. It may taste richer and less salty; check the label for wheat.',
      },
      {
        original: 'Cane vinegar',
        substitute: 'rice vinegar',
        explanation:
          'Use the same volume for a softer tang. White vinegar is sharper; add it gradually.',
      },
      {
        original: 'Chicken thighs',
        substitute: 'drumsticks',
        explanation:
          'Keep bone-in cuts and allow extra time as needed. Cook to 74°C / 165°F.',
      },
      {
        original: 'Whole peppercorns',
        substitute: 'ground pepper',
        explanation:
          'Start with ½ teaspoon. The flavor will spread more evenly through the sauce.',
      },
    ],
    tips: [
      'Avoid stirring right after adding vinegar so the raw acidity cooks off naturally.',
      'Adobo tastes even richer the next day once the flavors settle.',
    ],
    allergens: ['Soy', 'Wheat'],
    allergenNotice:
      'Allergens: soy and possible wheat. Check your soy sauce label. Refrigerate leftovers promptly in a covered container.',
  },
  {
    id: 'sinigang-na-hipon',
    dishName: 'Sinigang na Hipon',
    description:
      'A comforting sour Filipino shrimp soup with tamarind broth, tomatoes, and leafy kangkong.',
    category: 'Filipino Ulam',
    tags: ['Filipino Ulam', 'Seafood'],
    difficulty: 'Easy',
    preparationTime: 15,
    cookingTime: 20,
    servings: 4,
    estimatedCostPHP: 310,
    imageKey: 'sinigang',
    ingredients: [
      { name: 'Fresh shrimp', quantity: 400, unit: 'g', estimatedCostPHP: 200 },
      { name: 'Tomatoes, quartered', quantity: 2, unit: 'pcs', estimatedCostPHP: 18 },
      { name: 'Red onion, sliced', quantity: 1, unit: 'pc', estimatedCostPHP: 12 },
      { name: 'Radish (labanos), sliced', quantity: 1, unit: 'cup', estimatedCostPHP: 20 },
      { name: 'Kangkong leaves and stalks', quantity: 1, unit: 'bunch', estimatedCostPHP: 25 },
      { name: 'Tamarind soup base', quantity: 1, unit: 'pack', estimatedCostPHP: 20 },
      { name: 'Fish sauce (patis)', quantity: 2, unit: 'tbsp', estimatedCostPHP: 10 },
      { name: 'Long green chili', quantity: 2, unit: 'pcs', estimatedCostPHP: 5 },
      { name: 'Water', quantity: 6, unit: 'cups', estimatedCostPHP: 0 },
    ],
    instructions: [
      {
        step: 1,
        title: 'Simmer aromatics',
        description:
          'Bring water, onions, and tomatoes to a boil in a pot. Simmer 5 minutes until tomatoes soften.',
        durationMinutes: 6,
        tip: 'Lightly crush the tomatoes against the pot wall to enrich the broth.',
      },
      {
        step: 2,
        title: 'Cook the radish',
        description:
          'Add sliced labanos and simmer for 5 minutes until slightly tender.',
        durationMinutes: 5,
      },
      {
        step: 3,
        title: 'Season the broth',
        description:
          'Stir in the tamarind base and fish sauce. Taste and adjust sourness or saltiness.',
        durationMinutes: 2,
      },
      {
        step: 4,
        title: 'Add shrimp and greens',
        description:
          'Add shrimp, kangkong stalks, and green chili. Cook 3 minutes until shrimp turns pink, then fold in kangkong leaves and turn off heat.',
        durationMinutes: 4,
        tip: 'Avoid overcooking shrimp so it stays sweet and tender.',
      },
    ],
    substitutions: [
      {
        original: 'Fresh tamarind mix',
        substitute: 'calamansi juice',
        explanation:
          'Add 4 to 5 tablespoons of calamansi off the heat for a bright citrusy broth.',
      },
      {
        original: 'Kangkong',
        substitute: 'spinach or bok choy',
        explanation:
          'Fold in at the very last minute so the leaves stay vibrant green.',
      },
      {
        original: 'Fish sauce',
        substitute: 'sea salt',
        explanation:
          'Start with 1 teaspoon of salt and adjust gradually if avoiding fish products.',
      },
    ],
    tips: [
      'Leave shrimp heads on for a sweeter, deeper broth flavor.',
      'Serve piping hot alongside steamed white rice and patis with calamansi.',
    ],
    allergens: ['Shellfish', 'Fish'],
    allergenNotice:
      'Contains shellfish (shrimp) and fish sauce. Substitute salt if avoiding fish.',
  },
  {
    id: 'pancit-canton',
    dishName: 'Pancit Canton',
    description:
      'Savory stir-fried egg noodles tossed with crisp vegetables, sliced chicken, and calamansi.',
    category: 'Noodles',
    tags: ['Noodles', 'Filipino Ulam'],
    difficulty: 'Easy',
    preparationTime: 15,
    cookingTime: 15,
    servings: 4,
    estimatedCostPHP: 165,
    imageKey: 'pancit',
    ingredients: [
      { name: 'Pancit canton noodles', quantity: 250, unit: 'g', estimatedCostPHP: 45 },
      { name: 'Chicken breast, sliced', quantity: 150, unit: 'g', estimatedCostPHP: 45 },
      { name: 'Cabbage, shredded', quantity: 2, unit: 'cups', estimatedCostPHP: 20 },
      { name: 'Carrot, julienned', quantity: 1, unit: 'pc', estimatedCostPHP: 15 },
      { name: 'Snap peas or sitaw', quantity: 1, unit: 'cup', estimatedCostPHP: 18 },
      { name: 'Soy sauce', quantity: 3, unit: 'tbsp', estimatedCostPHP: 10 },
      { name: 'Garlic and onion', quantity: 1, unit: 'set', estimatedCostPHP: 12 },
      { name: 'Chicken broth or water', quantity: 2, unit: 'cups', estimatedCostPHP: 0 },
    ],
    instructions: [
      {
        step: 1,
        title: 'Sauté aromatics and chicken',
        description:
          'Heat oil in a wok, sauté garlic and onion, then cook chicken slices until no longer pink.',
        durationMinutes: 5,
      },
      {
        step: 2,
        title: 'Stir-fry vegetables',
        description:
          'Add carrots, snap peas, and cabbage. Toss for 2 minutes so vegetables stay crisp, then set aside.',
        durationMinutes: 3,
      },
      {
        step: 3,
        title: 'Simmer noodles in broth',
        description:
          'Pour broth and soy sauce into the wok. Bring to a boil, add pancit canton noodles, and toss until liquid absorbs.',
        durationMinutes: 5,
      },
      {
        step: 4,
        title: 'Combine and finish',
        description:
          'Return vegetables to the wok, toss evenly, season with black pepper, and serve with calamansi halves.',
        durationMinutes: 2,
      },
    ],
    substitutions: [
      {
        original: 'Chicken breast',
        substitute: 'firm tofu cubes',
        explanation: 'Pan-fry tofu until golden for a hearty vegetarian Pancit Canton.',
      },
      {
        original: 'Pancit canton noodles',
        substitute: 'bihon (rice vermicelli)',
        explanation: 'Soak bihon in water for 10 minutes before tossing in the seasoned broth.',
      },
    ],
    tips: [
      'Setting vegetables aside keeps them colorful and crunchy instead of soggy.',
    ],
    allergens: ['Wheat', 'Soy', 'Eggs'],
    allergenNotice: 'Egg noodles contain wheat and eggs; soy sauce contains soy and wheat.',
  },
  {
    id: 'chicken-inasal-rice',
    dishName: 'Chicken Inasal Rice',
    description:
      'Bacolod-style lemongrass and calamansi marinated grilled chicken served with garlic rice and dipping sauce.',
    category: 'Rice Meals',
    tags: ['Rice Meals', 'Chicken', 'Filipino Ulam'],
    difficulty: 'Medium',
    preparationTime: 20,
    cookingTime: 30,
    servings: 4,
    estimatedCostPHP: 260,
    imageKey: 'inasal',
    ingredients: [
      { name: 'Chicken leg quarters', quantity: 4, unit: 'pcs', estimatedCostPHP: 180 },
      { name: 'Lemongrass stalks, bruised', quantity: 2, unit: 'stalks', estimatedCostPHP: 15 },
      { name: 'Calamansi juice', quantity: 0.25, unit: 'cup', estimatedCostPHP: 15 },
      { name: 'Vinegar', quantity: 0.25, unit: 'cup', estimatedCostPHP: 8 },
      { name: 'Garlic, minced', quantity: 6, unit: 'cloves', estimatedCostPHP: 12 },
      { name: 'Ginger, grated', quantity: 1, unit: 'tbsp', estimatedCostPHP: 8 },
      { name: 'Annatto oil (atsuete)', quantity: 3, unit: 'tbsp', estimatedCostPHP: 12 },
      { name: 'Brown sugar', quantity: 1, unit: 'tbsp', estimatedCostPHP: 5 },
      { name: 'Salt and pepper', quantity: 1, unit: 'tsp', estimatedCostPHP: 5 },
    ],
    instructions: [
      {
        step: 1,
        title: 'Marinate the chicken',
        description:
          'Combine bruised lemongrass, calamansi, vinegar, garlic, ginger, sugar, and salt. Coat chicken and marinate at least 20 minutes.',
        durationMinutes: 20,
      },
      {
        step: 2,
        title: 'Preheat grill or pan',
        description:
          'Heat a grill or heavy skillet over medium heat and lightly oil the grates.',
        durationMinutes: 5,
      },
      {
        step: 3,
        title: 'Grill and baste',
        description:
          'Grill chicken 12–15 minutes per side, basting regularly with annatto oil until charred at edges and 74°C / 165°F inside.',
        durationMinutes: 25,
        tip: 'Keep heat medium so the skin browns without burning before the center cooks.',
      },
      {
        step: 4,
        title: 'Plate with rice',
        description:
          'Serve hot with garlic rice, calamansi, and soy-vinegar chili dipping sauce.',
        durationMinutes: 3,
      },
    ],
    substitutions: [
      {
        original: 'Charcoal grill',
        substitute: 'non-stick grill pan or air fryer',
        explanation: 'Cook at 190°C for 22–25 minutes, flipping and basting halfway through.',
      },
      {
        original: 'Annatto oil',
        substitute: 'paprika + cooking oil',
        explanation: 'Warm 1 tsp sweet paprika in 3 tbsp oil for a similar golden-orange glaze.',
      },
    ],
    tips: [
      'Score thick parts of the thigh lightly so the marinade reaches the bone.',
    ],
    allergens: ['Soy'],
    allergenNotice: 'Dipping sauce typically includes soy sauce; check label if avoiding soy or wheat.',
  },
  {
    id: 'ginisang-monggo',
    dishName: 'Ginisang Monggo',
    description:
      'Hearty sautéed mung bean stew simmered with garlic, tomatoes, and leafy greens — a budget-friendly Filipino favorite.',
    category: 'Vegetables',
    tags: ['Vegetables', 'Filipino Ulam'],
    difficulty: 'Easy',
    preparationTime: 10,
    cookingTime: 35,
    servings: 4,
    estimatedCostPHP: 95,
    imageKey: 'monggo',
    ingredients: [
      { name: 'Green mung beans (monggo)', quantity: 1, unit: 'cup', estimatedCostPHP: 32 },
      { name: 'Malunggay or spinach leaves', quantity: 2, unit: 'cups', estimatedCostPHP: 20 },
      { name: 'Tomatoes, chopped', quantity: 2, unit: 'pcs', estimatedCostPHP: 15 },
      { name: 'Garlic, minced', quantity: 4, unit: 'cloves', estimatedCostPHP: 10 },
      { name: 'Onion, diced', quantity: 1, unit: 'pc', estimatedCostPHP: 10 },
      { name: 'Fish sauce or salt', quantity: 1.5, unit: 'tbsp', estimatedCostPHP: 8 },
      { name: 'Water', quantity: 5, unit: 'cups', estimatedCostPHP: 0 },
    ],
    instructions: [
      {
        step: 1,
        title: 'Boil the mung beans',
        description:
          'Rinse mung beans and simmer in 4 cups of water for 25–30 minutes until soft and bursting.',
        durationMinutes: 28,
        tip: 'Soaking beans for 30 minutes beforehand cuts simmering time nearly in half.',
      },
      {
        step: 2,
        title: 'Sauté the base',
        description:
          'In another pan, sauté garlic, onion, and tomatoes in oil until juicy and fragrant.',
        durationMinutes: 4,
      },
      {
        step: 3,
        title: 'Simmer together',
        description:
          'Pour the softened mung beans and liquid into the pan. Season with fish sauce or salt and simmer 5 minutes.',
        durationMinutes: 5,
      },
      {
        step: 4,
        title: 'Fold in greens',
        description:
          'Stir in malunggay or spinach leaves, simmer 1 minute, and serve warm over rice.',
        durationMinutes: 2,
      },
    ],
    substitutions: [
      {
        original: 'Malunggay leaves',
        substitute: 'ampalaya leaves or spinach',
        explanation: 'Both wilt quickly and add fresh flavor to the creamy beans.',
      },
      {
        original: 'Fish sauce',
        substitute: 'soy sauce or salt',
        explanation: 'Keeps the dish completely plant-based and vegetarian.',
      },
    ],
    tips: [
      'Top with toasted garlic or crushed chicharon right before serving for crunch.',
    ],
    allergens: ['Fish'],
    allergenNotice: 'Uses optional fish sauce; swap with salt for a 100% plant-based dish.',
  },
  {
    id: 'turon',
    dishName: 'Turon',
    description:
      'Crispy caramelized saba banana and sweet jackfruit spring rolls fried to golden perfection.',
    category: 'Snacks',
    tags: ['Snacks', 'Desserts'],
    difficulty: 'Easy',
    preparationTime: 10,
    cookingTime: 15,
    servings: 6,
    estimatedCostPHP: 110,
    imageKey: 'turon',
    ingredients: [
      { name: 'Ripe saba bananas, halved', quantity: 6, unit: 'pcs', estimatedCostPHP: 45 },
      { name: 'Lumpia wrappers', quantity: 12, unit: 'pcs', estimatedCostPHP: 25 },
      { name: 'Brown sugar', quantity: 0.5, unit: 'cup', estimatedCostPHP: 15 },
      { name: 'Jackfruit strips (langka)', quantity: 0.5, unit: 'cup', estimatedCostPHP: 15 },
      { name: 'Cooking oil', quantity: 1, unit: 'cup', estimatedCostPHP: 10 },
    ],
    instructions: [
      {
        step: 1,
        title: 'Coat the bananas',
        description:
          'Slice saba bananas lengthwise and roll each slice lightly in brown sugar.',
        durationMinutes: 4,
      },
      {
        step: 2,
        title: 'Roll in wrappers',
        description:
          'Place banana and a strip of jackfruit on a lumpia wrapper, fold edges, roll tightly, and seal the tip with water.',
        durationMinutes: 6,
      },
      {
        step: 3,
        title: 'Fry and caramelize',
        description:
          'Fry in medium-hot oil until golden. Sprinkle remaining brown sugar into the oil so a glossy caramel coats each roll.',
        durationMinutes: 8,
        tip: 'Turn gently with tongs so the caramel coats evenly without burning.',
      },
      {
        step: 4,
        title: 'Cool briefly and enjoy',
        description:
          'Drain on a wire rack for 2 minutes so the caramel crisps up before serving.',
        durationMinutes: 2,
      },
    ],
    substitutions: [
      {
        original: 'Jackfruit',
        substitute: 'sweet potato strips (kamote)',
        explanation: 'Steamed kamote strips give a delicious cozy sweetness.',
      },
    ],
    tips: [
      'Let turon cool 2 minutes before biting — melted sugar inside is very hot!',
    ],
    allergens: ['Wheat'],
    allergenNotice: 'Lumpia wrappers are typically made from wheat flour.',
  },
  {
    id: 'chicken-tinola',
    dishName: 'Tinolang Manok',
    description:
      'A soothing Filipino ginger chicken soup with green papaya and malunggay leaves.',
    category: 'Filipino Ulam',
    tags: ['Filipino Ulam', 'Chicken'],
    difficulty: 'Easy',
    preparationTime: 10,
    cookingTime: 30,
    servings: 4,
    estimatedCostPHP: 215,
    imageKey: 'tinola',
    ingredients: [
      { name: 'Chicken cuts', quantity: 500, unit: 'g', estimatedCostPHP: 150 },
      { name: 'Green papaya, wedged', quantity: 1.5, unit: 'cups', estimatedCostPHP: 25 },
      { name: 'Fresh ginger, sliced', quantity: 2, unit: 'tbsp', estimatedCostPHP: 10 },
      { name: 'Garlic and onion', quantity: 1, unit: 'set', estimatedCostPHP: 12 },
      { name: 'Malunggay or chili leaves', quantity: 1, unit: 'cup', estimatedCostPHP: 10 },
      { name: 'Fish sauce (patis)', quantity: 2, unit: 'tbsp', estimatedCostPHP: 8 },
      { name: 'Water', quantity: 5, unit: 'cups', estimatedCostPHP: 0 },
    ],
    instructions: [
      {
        step: 1,
        title: 'Sauté ginger and chicken',
        description:
          'Sauté ginger, garlic, and onion until fragrant. Add chicken and fish sauce, cooking 5 minutes until lightly seared.',
        durationMinutes: 6,
      },
      {
        step: 2,
        title: 'Simmer the broth',
        description:
          'Add water, bring to a boil, skim any foam, and simmer 15 minutes.',
        durationMinutes: 15,
      },
      {
        step: 3,
        title: 'Add papaya',
        description:
          'Add green papaya wedges and simmer 8 minutes until fork-tender.',
        durationMinutes: 8,
      },
      {
        step: 4,
        title: 'Finish with leaves',
        description:
          'Turn off heat, add malunggay or chili leaves, cover for 1 minute, and serve hot.',
        durationMinutes: 2,
      },
    ],
    substitutions: [
      {
        original: 'Green papaya',
        substitute: 'sayote (chayote)',
        explanation: 'Cut sayote into wedges; it cooks slightly faster than papaya.',
      },
    ],
    tips: [
      'Sautéing the chicken in patis before adding water deepens the flavor of the clear broth.',
    ],
    allergens: ['Fish'],
    allergenNotice: 'Seasoned with fish sauce (patis). Replace with salt if allergic to fish.',
  },
  {
    id: 'tapsilog',
    dishName: 'Beef Tapsilog',
    description:
      'Savory cured beef tapa paired with crispy garlic fried rice and a sunny-side-up egg.',
    category: 'Rice Meals',
    tags: ['Rice Meals', 'Filipino Ulam'],
    difficulty: 'Easy',
    preparationTime: 15,
    cookingTime: 15,
    servings: 2,
    estimatedCostPHP: 190,
    imageKey: 'tapsilog',
    ingredients: [
      { name: 'Thinly sliced beef sirloin', quantity: 250, unit: 'g', estimatedCostPHP: 130 },
      { name: 'Soy sauce', quantity: 3, unit: 'tbsp', estimatedCostPHP: 10 },
      { name: 'Calamansi juice', quantity: 2, unit: 'tbsp', estimatedCostPHP: 8 },
      { name: 'Garlic, minced', quantity: 6, unit: 'cloves', estimatedCostPHP: 12 },
      { name: 'Day-old cooked rice', quantity: 2, unit: 'cups', estimatedCostPHP: 14 },
      { name: 'Eggs', quantity: 2, unit: 'pcs', estimatedCostPHP: 16 },
    ],
    instructions: [
      {
        step: 1,
        title: 'Marinate the beef',
        description:
          'Toss beef with soy sauce, calamansi, half the garlic, pinch of sugar, and cracked pepper for 15 minutes.',
        durationMinutes: 15,
      },
      {
        step: 2,
        title: 'Cook the garlic rice',
        description:
          'Toast remaining garlic in oil until light golden, add day-old rice and salt, and stir-fry 4 minutes.',
        durationMinutes: 5,
      },
      {
        step: 3,
        title: 'Pan-fry beef and eggs',
        description:
          'Sear beef tapa over high heat until caramelized on the edges. Fry eggs sunny-side up and plate together.',
        durationMinutes: 8,
      },
    ],
    substitutions: [
      {
        original: 'Beef sirloin',
        substitute: 'thinly sliced pork shoulder',
        explanation: 'Pork tapa marinates identically and is often more budget-friendly.',
      },
    ],
    tips: [
      'Use chilled day-old rice so each grain stays separate when frying.',
    ],
    allergens: ['Soy', 'Wheat', 'Eggs'],
    allergenNotice: 'Contains eggs and soy sauce (soy/wheat).',
  },
  {
    id: 'tomato-egg-stirfry',
    dishName: 'Garlic Tomato & Egg Stir-Fry',
    description:
      'A quick, comforting 10-minute weeknight dish of fluffy scrambled eggs folded into juicy garlicky tomatoes.',
    category: 'International',
    tags: ['International', 'Vegetables', 'Rice Meals'],
    difficulty: 'Easy',
    preparationTime: 5,
    cookingTime: 8,
    servings: 2,
    estimatedCostPHP: 75,
    imageKey: 'tomatoEgg',
    ingredients: [
      { name: 'Eggs', quantity: 4, unit: 'pcs', estimatedCostPHP: 32 },
      { name: 'Ripe tomatoes, wedged', quantity: 3, unit: 'pcs', estimatedCostPHP: 25 },
      { name: 'Garlic, minced', quantity: 3, unit: 'cloves', estimatedCostPHP: 8 },
      { name: 'Spring onions, chopped', quantity: 2, unit: 'stalks', estimatedCostPHP: 5 },
      { name: 'Salt, sugar, and oil', quantity: 1, unit: 'set', estimatedCostPHP: 5 },
    ],
    instructions: [
      {
        step: 1,
        title: 'Soft-scramble the eggs',
        description:
          'Whisk eggs with a pinch of salt. Cook quickly in oiled pan until softly set, then transfer to a plate.',
        durationMinutes: 2,
      },
      {
        step: 2,
        title: 'Cook the tomatoes',
        description:
          'Sauté garlic, add tomato wedges with a pinch of sugar and salt, and cook 3 minutes until saucy.',
        durationMinutes: 4,
      },
      {
        step: 3,
        title: 'Fold eggs back in',
        description:
          'Return eggs to the pan, gently toss to coat in tomato sauce, top with spring onions, and serve over hot rice.',
        durationMinutes: 2,
      },
    ],
    substitutions: [
      {
        original: 'Spring onions',
        substitute: 'red onion slices',
        explanation: 'Sauté thin red onion slices alongside garlic for extra sweetness.',
      },
    ],
    tips: [
      'A small pinch of sugar balances the natural tartness of ripe tomatoes.',
    ],
    allergens: ['Eggs'],
    allergenNotice: 'Contains eggs.',
  },
];

export function findSeedRecipeById(id: string): Recipe | undefined {
  return SEED_RECIPES.find((r) => r.id === id);
}

export function findSeedRecipeByName(name: string): Recipe | undefined {
  const lower = name.trim().toLowerCase();
  return SEED_RECIPES.find(
    (r) =>
      r.dishName.toLowerCase() === lower ||
      r.dishName.toLowerCase().includes(lower) ||
      lower.includes(r.dishName.toLowerCase())
  );
}
