export type Difficulty = 'easy' | 'medium' | 'hard';

export interface WordEntry {
  en: string;
  bn: string;
  difficulty: Difficulty;
}

export interface Category {
  id: string;
  en: string;
  bn: string;
  words: WordEntry[];
}

// Source: spy_game_word_bank.csv (17 categories, easy / medium / hard).
// Format:  CATEGORY id|en|bn   then lines of  En|Bn|difficulty
const RAW = `
CATEGORY bd_daily_life|Everyday Bangladesh|বাংলাদেশের দৈনন্দিন জীবন
Rickshaw|রিকশা|easy
CNG|সিএনজি|easy
Tea Stall|চায়ের দোকান|easy
Bazar|বাজার|easy
Grocery Shop|মুদির দোকান|easy
Mosque|মসজিদ|easy
School|স্কুল|easy
Coaching Centre|কোচিং সেন্টার|easy
Pharmacy|ফার্মেসি|easy
Salon|স্যালুন|easy
Tailor Shop|দর্জির দোকান|easy
Street Vendor|ফেরিওয়ালা|easy
Ferry Ghat|ফেরিঘাট|easy
Bus Stop|বাসস্ট্যান্ড|easy
Rainy Day|বৃষ্টির দিন|easy
Power Cut|বিদ্যুৎ চলে যাওয়া|easy
Water Tank|পানির ট্যাংক|easy
Rooftop|ছাদ|easy
Neighbour|প্রতিবেশী|easy
Wedding|বিয়ে|easy
Muezzin|মুয়াজ্জিন|hard
Imam|ইমাম|hard
Wedding Caterer|বিয়ের খাবারের আয়োজনকারী|hard
Landlord|বাড়িওয়ালা|hard
Caretaker|কেয়ারটেকার|hard
Village Doctor|গ্রাম্য ডাক্তার|hard
Courier Office|কুরিয়ার অফিস|hard
Community Clinic|কমিউনিটি ক্লিনিক|hard
CATEGORY bd_food|Bangladeshi Food|বাংলাদেশি খাবার
Kacchi Biryani|কাচ্চি বিরিয়ানি|easy
Tehari|তেহারি|easy
Fuchka|ফুচকা|easy
Chotpoti|চটপটি|easy
Jhalmuri|ঝালমুড়ি|easy
Singara|সিঙ্গারা|easy
Samosa|সমুচা|easy
Pitha|পিঠা|easy
Bhapa Pitha|ভাপা পিঠা|easy
Patishapta|পাটিসাপটা|medium
Panta Bhat|পান্তা ভাত|easy
Hilsa|ইলিশ|easy
Shutki|শুঁটকি|easy
Dal-Bhat|ডাল-ভাত|easy
Khichuri|খিচুড়ি|easy
Paratha|পরোটা|easy
Halim|হালিম|easy
Borhani|বোরহানি|easy
Mishti Doi|মিষ্টি দই|easy
Rasgulla|রসগোল্লা|easy
Chomchom|চমচম|easy
Jilapi|জিলাপি|easy
Puri|পুরি|easy
Beguni|বেগুনি|easy
Mezbani Beef|মেজবানি গরুর মাংস|medium
Bakarkhani|বাকরখানি|hard
Chui Jhal|চুই ঝাল|hard
Shutki Bhorta|শুঁটকি ভর্তা|hard
Puli Pitha|পুলি পিঠা|hard
Dudh Chitoi|দুধ চিতই|hard
Kalo Bhuna|কালো ভুনা|hard
Muri Ghonto|মুড়িঘণ্ট|hard
Hog Plum Pickle|আমড়া আচার|hard
CATEGORY bd_places|Places in Bangladesh|বাংলাদেশের জায়গা
Cox's Bazar|কক্সবাজার|medium
Saint Martin|সেন্ট মার্টিন|medium
Sundarbans|সুন্দরবন|medium
Sajek|সাজেক|medium
Kuakata|কুয়াকাটা|medium
Lalbagh Fort|লালবাগ কেল্লা|medium
Ahsan Manzil|আহসান মঞ্জিল|medium
National Zoo|জাতীয় চিড়িয়াখানা|medium
National Museum|জাতীয় জাদুঘর|medium
Hatirjheel|হাতিরঝিল|medium
Ramna Park|রমনা পার্ক|medium
National Parliament|জাতীয় সংসদ ভবন|medium
Padma Bridge|পদ্মা সেতু|medium
Jaflong|জাফলং|medium
Tea Garden|চা-বাগান|medium
Kaptai Lake|কাপ্তাই হ্রদ|medium
Shahjalal Shrine|হযরত শাহজালাল (র.) মাজার|medium
Shat Gombuj Mosque|ষাট গম্বুজ মসজিদ|medium
New Market|নিউ মার্কেট|medium
Sadarghat|সদরঘাট|medium
Mahasthangarh|মহাস্থানগড়|hard
Paharpur|পাহাড়পুর|hard
Mainamati|ময়নামতি|hard
Bichanakandi|বিছানাকান্দি|hard
Ratargul|রাতারগুল|hard
Tanguar Haor|টাঙ্গুয়ার হাওর|hard
Nikli Haor|নিকলী হাওর|hard
Kantajew Temple|কান্তজির মন্দির|hard
CATEGORY bd_transport|Transport in Bangladesh|বাংলাদেশের যানবাহন
Local Bus|লোকাল বাস|easy
Double-Decker Bus|দোতলা বাস|easy
Launch|লঞ্চ|easy
Train|ট্রেন|easy
Metro Rail|মেট্রোরেল|easy
Rickshaw|রিকশা|easy
CNG Auto-Rickshaw|সিএনজি অটোরিকশা|easy
Easy Bike|ইজিবাইক|easy
Van|ভ্যান|easy
Motorcycle|মোটরসাইকেল|easy
School Bus|স্কুল বাস|easy
Ambulance|অ্যাম্বুলেন্স|easy
Truck|ট্রাক|easy
Pickup Van|পিকআপ ভ্যান|easy
Ferry|ফেরি|easy
Cycle|সাইকেল|easy
Boat|নৌকা|easy
Horse Cart|ঘোড়ার গাড়ি|easy
Ride-Sharing Bike|রাইড শেয়ারিং বাইক|easy
Airport Shuttle|বিমানবন্দরের বাস|easy
Rickshaw Garage|রিকশার গ্যারেজ|hard
Engine Boat|ইঞ্জিনচালিত নৌকা|hard
Trawler|ট্রলার|hard
Goods Train|মালবাহী ট্রেন|hard
Railway Crossing|রেলক্রসিং|hard
Bus Counter|বাস কাউন্টার|hard
Tempo|টেম্পু|hard
Human Hauler|হিউম্যান হলার|hard
CATEGORY bd_culture|Culture & Festivals|সংস্কৃতি ও উৎসব
Pohela Boishakh|পহেলা বৈশাখ|easy
Eid|ঈদ|easy
Durga Puja|দুর্গাপূজা|easy
Victory Day|বিজয় দিবস|easy
Independence Day|স্বাধীনতা দিবস|easy
Language Martyrs' Day|শহীদ দিবস|easy
Book Fair|বইমেলা|easy
Boishakhi Mela|বৈশাখী মেলা|easy
Wedding Holud|গায়ে হলুদ|easy
Nabanna|নবান্ন|easy
Cricket Match|ক্রিকেট ম্যাচ|easy
Village Fair|গ্রাম্য মেলা|easy
Jatra|যাত্রাপালা|easy
Baul Song|বাউল গান|easy
Rickshaw Art|রিকশা আর্ট|easy
Kite Flying|ঘুড়ি ওড়ানো|easy
Mehendi|মেহেদি|easy
Shakrain|সাকরাইন|medium
Jamdani|জামদানি|medium
Nakshi Kantha|নকশিকাঁথা|medium
Poush Mela|পৌষ মেলা|hard
Gambhira|গম্ভীরা|hard
Bhawaiya Song|ভাওয়াইয়া গান|hard
Jari Gaan|জারি গান|hard
Sari Gaan|সারি গান|hard
Alpana|আল্পনা|hard
Pottery Fair|মাটির জিনিসের মেলা|hard
Traditional Boat Race|নৌকাবাইচ|hard
CATEGORY bd_home|Home & Household|ঘর ও গৃহস্থালি
Mosquito Net|মশারি|easy
Plastic Chair|প্লাস্টিকের চেয়ার|easy
Water Filter|পানির ফিল্টার|easy
Rice Cooker|রাইস কুকার|easy
Pressure Cooker|প্রেশার কুকার|easy
Ceiling Fan|সিলিং ফ্যান|easy
Hand Fan|হাতপাখা|easy
Tube Well|নলকূপ|easy
Water Jar|পানির জার|easy
Kerosene Lamp|কুপি বাতি|easy
Lungi|লুঙ্গি|easy
Gamcha|গামছা|easy
Paan Dan|পানের বাটা|easy
Tiffin Box|টিফিন বক্স|easy
Broom|ঝাড়ু|easy
Bucket|বালতি|easy
Pillow|বালিশ|easy
Mattress|তোশক|easy
Clothesline|কাপড় শুকানোর দড়ি|easy
Umbrella|ছাতা|easy
Kulo|কুলা|hard
Dhenki|ঢেঁকি|hard
Shital Pati|শীতল পাটি|hard
Piri|পিঁড়ি|hard
Hurricane Lantern|হ্যারিকেন|hard
Earthen Water Pot|মাটির কলস|hard
Chatai|চাটাই|hard
Jute Rope|পাটের দড়ি|hard
CATEGORY school|School & Play|স্কুল ও খেলাধুলা
School Bag|স্কুল ব্যাগ|easy
Blackboard|ব্ল্যাকবোর্ড|easy
Chalk|চক|easy
Pencil|পেন্সিল|easy
Eraser|রাবার|easy
Lunchbox|টিফিন বক্স|easy
Water Bottle|পানির বোতল|easy
Homework|বাড়ির কাজ|easy
Exam Hall|পরীক্ষার হল|easy
Report Card|রিপোর্ট কার্ড|easy
Classroom|শ্রেণিকক্ষ|easy
Library|লাইব্রেরি|easy
Playground|খেলার মাঠ|easy
School Bell|স্কুলের ঘণ্টা|easy
Cricket Bat|ক্রিকেট ব্যাট|easy
Football|ফুটবল|easy
Badminton Racket|ব্যাডমিন্টন র‍্যাকেট|easy
Skipping Rope|দড়িলাফের দড়ি|easy
Marbles|মার্বেল|easy
Ludo|লুডু|easy
Geometry Box|জ্যামিতি বক্স|hard
Globe|গ্লোব|hard
School Debate|স্কুল বিতর্ক|hard
Science Fair|বিজ্ঞান মেলা|hard
Annual Sports Day|বার্ষিক ক্রীড়া প্রতিযোগিতা|hard
School Magazine|স্কুল ম্যাগাজিন|hard
School Monitor|ক্লাস ক্যাপ্টেন|hard
Practical Exam|ব্যবহারিক পরীক্ষা|hard
CATEGORY market|Shops & Shopping|দোকানপাট ও কেনাকাটা
Supermarket|সুপারমার্কেট|easy
Clothing Store|কাপড়ের দোকান|easy
Fish Market|মাছের বাজার|easy
Vegetable Market|সবজির বাজার|easy
Bookshop|বইয়ের দোকান|easy
Sweet Shop|মিষ্টির দোকান|easy
Bakery|বেকারি|easy
Restaurant|রেস্তোরাঁ|easy
Street Food Cart|ফুচকার/স্ট্রিট ফুডের গাড়ি|easy
Shopping Mall|শপিং মল|easy
Cashier|ক্যাশিয়ার|easy
Shopping Basket|কেনাকাটার ঝুড়ি|easy
Price Tag|দামের ট্যাগ|easy
Bargaining|দরদাম|easy
Delivery Rider|ডেলিভারি রাইডার|easy
Mobile Recharge Shop|মোবাইল রিচার্জের দোকান|easy
Hardware Store|হার্ডওয়্যারের দোকান|easy
Fruit Seller|ফল বিক্রেতা|easy
Butcher Shop|মাংসের দোকান|easy
Pharmacy|ফার্মেসি|easy
Wholesale Market|পাইকারি বাজার|hard
Pawn Shop|বন্ধকী দোকান|hard
Auction|নিলাম|hard
Fish Auction|মাছের আড়ত|hard
Cold Storage|হিমাগার|hard
Warehouse|গুদাম|hard
Fitting Room|কাপড় বদলানোর ঘর|hard
Shopping Receipt|কেনাকাটার রসিদ|hard
CATEGORY nature|Nature & Weather|প্রকৃতি ও আবহাওয়া
Rain|বৃষ্টি|easy
Thunderstorm|বজ্রঝড়|easy
Flood|বন্যা|easy
Cyclone|ঘূর্ণিঝড়|easy
Rainbow|রংধনু|easy
River|নদী|easy
Pond|পুকুর|easy
Sea Beach|সমুদ্রসৈকত|easy
Forest|জঙ্গল|easy
Tea Garden|চা-বাগান|easy
Paddy Field|ধানক্ষেত|easy
Waterfall|ঝরনা|easy
Mountain|পাহাড়|easy
Sunset|সূর্যাস্ত|easy
Full Moon|পূর্ণিমা|easy
Fog|কুয়াশা|easy
Winter Morning|শীতের সকাল|easy
Summer Heat|গরমের দিন|easy
Mango Tree|আমগাছ|easy
Lotus|পদ্মফুল|easy
Mangrove Forest|ম্যানগ্রোভ বন|hard
Tidal Wave|জলোচ্ছ্বাস|hard
Estuary|নদীর মোহনা|hard
Wetland|জলাভূমি|hard
Sandbar|চর|hard
Dew|শিশির|hard
Eclipse|গ্রহণ|hard
Landslide|ভূমিধস|hard
CATEGORY animals|Animals|প্রাণী
Cat|বিড়াল|easy
Dog|কুকুর|easy
Cow|গরু|easy
Goat|ছাগল|easy
Chicken|মুরগি|easy
Duck|হাঁস|easy
Crow|কাক|easy
Pigeon|কবুতর|easy
Fish|মাছ|easy
Tiger|বাঘ|easy
Elephant|হাতি|easy
Monkey|বানর|easy
Snake|সাপ|easy
Frog|ব্যাঙ|easy
Butterfly|প্রজাপতি|easy
Dolphin|ডলফিন|easy
Penguin|পেঙ্গুইন|easy
Lion|সিংহ|easy
Rabbit|খরগোশ|easy
Horse|ঘোড়া|easy
Kingfisher|মাছরাঙা|hard
Heron|বক|hard
Mongoose|বেজি|hard
Monitor Lizard|গুইসাপ|hard
Jackal|শেয়াল|hard
Porcupine|সজারু|hard
Otter|ভোঁদড়|hard
Woodpecker|কাঠঠোকরা|hard
CATEGORY jobs|Jobs & People|পেশা ও মানুষ
Teacher|শিক্ষক|easy
Doctor|ডাক্তার|easy
Nurse|নার্স|easy
Police Officer|পুলিশ|easy
Firefighter|ফায়ার সার্ভিস কর্মী|easy
Farmer|কৃষক|easy
Driver|চালক|easy
Shopkeeper|দোকানদার|easy
Chef|রাঁধুনি|easy
Cricket Player|ক্রিকেট খেলোয়াড়|easy
Singer|গায়ক|easy
Actor|অভিনেতা|easy
Photographer|ফটোগ্রাফার|easy
Tailor|দর্জি|easy
Barber|নাপিত|easy
Fisherman|জেলে|easy
Construction Worker|নির্মাণশ্রমিক|easy
Delivery Rider|ডেলিভারি রাইডার|easy
Bus Conductor|বাস কন্ডাক্টর|easy
Pilot|বিমানচালক|easy
Blacksmith|কামার|hard
Potter|কুমার|hard
Weaver|তাঁতি|hard
Boatman|মাঝি|hard
Midwife|ধাত্রী|hard
Carpenter|কাঠমিস্ত্রি|hard
Goldsmith|স্বর্ণকার|hard
Street Performer|পথশিল্পী|hard
CATEGORY food_world|Food Around the World|বিশ্বের খাবার
Pizza|পিজা|easy
Burger|বার্গার|easy
French Fries|ফ্রেঞ্চ ফ্রাই|easy
Sandwich|স্যান্ডউইচ|easy
Noodles|নুডলস|easy
Pasta|পাস্তা|easy
Sushi|সুশি|medium
Tacos|টাকোস|medium
Pancake|প্যানকেক|easy
Donut|ডোনাট|easy
Ice Cream|আইসক্রিম|easy
Popcorn|পপকর্ন|easy
Chocolate|চকলেট|easy
Cake|কেক|easy
Fried Chicken|ফ্রাইড চিকেন|easy
Hot Dog|হট ডগ|easy
Soup|স্যুপ|easy
Mango Juice|আমের জুস|easy
Milkshake|মিল্কশেক|easy
Coffee|কফি|easy
Ramen|রামেন|hard
Croissant|ক্রসাঁ|hard
Paella|পায়েয়া|hard
Dumpling|ডাম্পলিং|hard
Falafel|ফালাফেল|hard
Lasagna|লাসানিয়া|hard
Kimchi|কিমচি|hard
Cheesecake|চিজকেক|hard
CATEGORY objects|Everyday Objects|দৈনন্দিন জিনিস
Mobile Phone|মোবাইল ফোন|easy
Television|টেলিভিশন|easy
Laptop|ল্যাপটপ|easy
Headphones|হেডফোন|easy
Camera|ক্যামেরা|easy
Clock|ঘড়ি|easy
Mirror|আয়না|easy
Toothbrush|টুথব্রাশ|easy
Sunglasses|সানগ্লাস|easy
Suitcase|স্যুটকেস|easy
Flashlight|টর্চলাইট|easy
Refrigerator|ফ্রিজ|easy
Washing Machine|ওয়াশিং মেশিন|easy
Microwave|মাইক্রোওয়েভ|easy
Sewing Machine|সেলাই মেশিন|easy
Key|চাবি|easy
Lock|তালা|easy
Wallet|মানিব্যাগ|easy
Comb|চিরুনি|easy
Water Bottle|পানির বোতল|easy
Binoculars|দূরবীন|hard
Compass|কম্পাস|hard
Thermos Flask|থার্মোস|hard
Stapler|স্ট্যাপলার|hard
Screwdriver|স্ক্রু ড্রাইভার|hard
Measuring Tape|মাপার ফিতা|hard
Doorbell|কলিং বেল|hard
Extension Cord|এক্সটেনশন তার|hard
CATEGORY world_places|Famous Places|বিখ্যাত জায়গা
Eiffel Tower|আইফেল টাওয়ার|medium
Taj Mahal|তাজমহল|medium
Great Wall of China|চীনের মহাপ্রাচীর|medium
Burj Khalifa|বুর্জ খলিফা|medium
Statue of Liberty|স্ট্যাচু অব লিবার্টি|medium
Disneyland|ডিজনিল্যান্ড|medium
Mount Everest|মাউন্ট এভারেস্ট|medium
Pyramids of Egypt|মিশরের পিরামিড|medium
Niagara Falls|নায়াগ্রা জলপ্রপাত|medium
Big Ben|বিগ বেন|medium
Colosseum|কলোসিয়াম|medium
Dubai Airport|দুবাই বিমানবন্দর|medium
London|লন্ডন|medium
New York|নিউ ইয়র্ক|medium
Tokyo|টোকিও|medium
Paris|প্যারিস|medium
Mecca|মক্কা|medium
Kashmir|কাশ্মীর|medium
Maldives|মালদ্বীপ|medium
Singapore|সিঙ্গাপুর|medium
Petra|পেত্রা|hard
Angkor Wat|আংকর ভাট|hard
Stonehenge|স্টোনহেঞ্জ|hard
Mount Fuji|মাউন্ট ফুজি|hard
Machu Picchu|মাচু পিচু|hard
Great Barrier Reef|গ্রেট ব্যারিয়ার রিফ|hard
Leaning Tower of Pisa|পিসার হেলানো টাওয়ার|hard
Venice|ভেনিস|hard
CATEGORY sports|Sports & Games|খেলাধুলা ও খেলা
Cricket|ক্রিকেট|easy
Football|ফুটবল|easy
Badminton|ব্যাডমিন্টন|easy
Volleyball|ভলিবল|easy
Basketball|বাস্কেটবল|easy
Kabaddi|কাবাডি|easy
Chess|দাবা|easy
Carrom|ক্যারম|easy
Ludo|লুডু|easy
Hide and Seek|লুকোচুরি|easy
Dancing|নাচ|easy
Swimming|সাঁতার|easy
Cycling|সাইকেল চালানো|easy
Running Race|দৌড় প্রতিযোগিতা|easy
Table Tennis|টেবিল টেনিস|easy
Wrestling|কুস্তি|easy
Skipping|দড়িলাফ|easy
Video Game|ভিডিও গেম|easy
Kite Flying|ঘুড়ি ওড়ানো|easy
Fishing|মাছ ধরা|easy
Archery|তীরন্দাজি|hard
Gymnastics|জিমন্যাস্টিকস|hard
Fencing|ফেন্সিং|hard
Polo|পোলো|hard
Hockey|হকি|hard
Squash|স্কোয়াশ|hard
Rowing|নৌকা বাইচ|hard
Rugby|রাগবি|hard
CATEGORY clothing|Clothes & Accessories|পোশাক ও অনুষঙ্গ
Shirt|শার্ট|easy
T-Shirt|টি-শার্ট|easy
Pants|প্যান্ট|easy
Jeans|জিন্স|easy
Panjabi|পাঞ্জাবি|easy
Saree|শাড়ি|easy
Salwar Kameez|সালোয়ার-কামিজ|easy
Lungi|লুঙ্গি|easy
Hijab|হিজাব|easy
Cap|টুপি|easy
Shoes|জুতা|easy
Sandals|স্যান্ডেল|easy
Socks|মোজা|easy
Belt|বেল্ট|easy
Watch|হাতঘড়ি|easy
School Uniform|স্কুলের পোশাক|easy
Raincoat|রেইনকোট|easy
Jacket|জ্যাকেট|easy
Scarf|মাফলার|easy
Wedding Dress|বিয়ের পোশাক|easy
Kurta|কুর্তা|hard
Waistcoat|কটি|hard
Petticoat|সায়া|hard
Anklet|নূপুর|hard
Brooch|ব্রোচ|hard
Cufflinks|কাফলিংক|hard
Embroidery|নকশিকাজ|hard
Loom|তাঁত|hard
CATEGORY events|Common Events & Situations|সাধারণ ঘটনা ও পরিস্থিতি
Birthday Party|জন্মদিনের অনুষ্ঠান|easy
Wedding|বিয়ে|easy
Picnic|বনভোজন|easy
School Assembly|স্কুলের সমাবেশ|easy
Job Interview|চাকরির ইন্টারভিউ|easy
Family Dinner|পারিবারিক রাতের খাবার|easy
Bus Journey|বাস ভ্রমণ|easy
Train Journey|ট্রেন ভ্রমণ|easy
Power Outage|বিদ্যুৎ চলে যাওয়া|easy
Rainy Afternoon|বৃষ্টির বিকেল|easy
Shopping|কেনাকাটা|easy
Hospital Visit|হাসপাতালে যাওয়া|easy
Football Match|ফুটবল ম্যাচ|easy
Exam Day|পরীক্ষার দিন|easy
Holiday|ছুটির দিন|easy
Housewarming|নতুন বাড়ির অনুষ্ঠান|easy
Surprise Party|সারপ্রাইজ পার্টি|easy
Lost Luggage|হারানো লাগেজ|easy
Traffic Jam|যানজট|easy
Queue|লাইন|easy
Naming Ceremony|নামকরণ অনুষ্ঠান|hard
Household Milad|মিলাদ মাহফিল|hard
Farewell Party|বিদায় অনুষ্ঠান|hard
Harvest Festival|ফসল কাটার উৎসব|hard
Blood Donation Camp|রক্তদান কর্মসূচি|hard
Charity Auction|দাতব্য নিলাম|hard
Cultural Programme|সাংস্কৃতিক অনুষ্ঠান|hard
Village Arbitration|গ্রাম্য সালিশ|hard
`;

function parse(): Category[] {
  const categories: Category[] = [];
  let current: Category | null = null;
  for (const line of RAW.split('\n')) {
    const row = line.trim();
    if (!row) continue;
    if (row.startsWith('CATEGORY ')) {
      const [id, en, bn] = row.slice(9).split('|');
      current = { id, en, bn, words: [] };
      categories.push(current);
      continue;
    }
    if (!current) continue;
    const [en, bn, difficulty] = row.split('|');
    current.words.push({ en, bn, difficulty: difficulty as Difficulty });
  }
  return categories;
}

export const CATEGORIES: Category[] = parse();

export const TOTAL_WORDS = CATEGORIES.reduce((sum, c) => sum + c.words.length, 0);

export const DIFFICULTY_ORDER: Difficulty[] = ['easy', 'medium', 'hard'];

export function levelIndex(d: Difficulty): number {
  return DIFFICULTY_ORDER.indexOf(d);
}
