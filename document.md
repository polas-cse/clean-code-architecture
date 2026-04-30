Why Your Spring Boot App Breaks After 6 Months — And How Clean Architecture Fixes It

Why Does This Even Exist?
Imagine তুমি একটা Spring Boot app বানাইলা। Business logic controller-এ, repository directly service-এ inject, entity directly response-এ পাঠাও। কাজ চলে — কিন্তু ৬ মাস পরে? একটা জায়গা touch করলে ৫ জায়গা ভাঙে। Test লেখা যায় না। Database change করতে গেলে পুরো app নতুন করে লিখতে হয়। Uncle Bob এর Clean Architecture এই সমস্যাটাই solve করে। তাঁর একটাই নিয়ম:
🎯 "Inner layers never know about outer layers. Dependencies always point inward." বাকি সব এই একটা নিয়ম থেকে আসে।

🧅 The Onion — Layers Explained
Image-এ যে concentric circles দেখছো, সেটা হলো dependency direction। যত ভেতরে, তত stable, তত framework-independent। বাইরের layer যেকোনো সময় replace করা যাবে — ভেতরের কিছুই touch করতে হবে না।

1️ Entity (Domain)—The Pure Core
Entity হলো তোমার application-এর হৃদয়। User, Order, Product, BookingRecord — এগুলো entity। এখানে business rules থাকে যেগুলো কোনোদিন change হয় না। Framework change হলেও না, database change হলেও না। সবচেয়ে গুরুত্বপূর্ণ কথা হলো — Entity একটা plain Java class। এখানে কোনো Spring annotation নেই, কোনো JPA নেই, কোনো framework dependency নেই। কারণ business rules change হয় business requirement change হলে — technology বদলালে না। তাই এটাকে সবার থেকে আলাদা এবং সবচেয়ে ভেতরে রাখো।

2️ DTO (Data Transfer Object) — The Messenger
DTO হলো data বহন করার জন্য simple carrier class। Entity কে কখনো directly controller থেকে receive করা উচিত না বা response হিসেবে পাঠানো উচিত না — DTO এই কাজ করে। কেন? কারণ Entity-তে sensitive field থাকতে পারে যেমন password বা internal flags — যেগুলো কখনো client-এর কাছে যাওয়া উচিত না। আবার API-তে যা আসে আর domain object-এ যা থাকে সেটা সবসময় same না। DTO দিয়ে validation করাও সহজ। Request আসে RequestDTO হিসেবে, response যায় ResponseDTO হিসেবে। Entity কখনো controller layer-এ আসে না।

3️ Port (Interface / Contract) — The Most Important Piece
Port হলো একটা interface — একটা contract। এটাই Clean Architecture-এর সবচেয়ে গুরুত্বপূর্ণ concept। Domain layer বলে দেয়: "আমার এই কাজটা করার দরকার" — কিন্তু কে করবে, কীভাবে করবে সেটা জানে না এবং জানতে চায় না। Real life analogy: তুমি hotel-এ গেছো। Receptionist-কে বললা "আমার একটা room দরকার।" তুমি জানো না room কোন floor-এ, AC কোন company-এর, কীভাবে clean হয়। তুমি শুধু contract করেছো — room পাবো। এটাই Port। UserRepositoryPort একটা interface হিসেবে domain-এ থাকে। Spring নেই, JPA নেই, Database নেই — শুধু method signatures। এটাই Dependency Inversion Principle (DIP) এর practical প্রয়োগ। Domain defines the rule, infrastructure follows it.

4️ Repository (Spring Data) — The Database Tool
এটা Spring Data JPA-এর actual repository যেটা JpaRepository extend করে। কিন্তু এটা infrastructure layer-এ থাকে। Domain এটা directly চেনে না, directly import করে না। এখানে আরেকটা important point — infrastructure-এ আলাদা একটা JPA Entity থাকে যেটা database representation। এটা domain-এর Entity-এর থেকে আলাদা। JPA Entity database-এর সাথে কথা বলে, Domain Entity business rules জানে। দুটো আলাদা concern, তাই দুটো আলাদা class।

5️ Adapter (Implementation) — The Bridge
Adapter হলো সেই class যেটা Port implement করে এবং ভেতরে Spring Data use করে কাজ করে। এটা domain-এর contract পূরণ করে infrastructure দিয়ে। এটাই সবচেয়ে গুরুত্বপূর্ণ bridge পুরো architecture-এ। UseCase যখন Port-এর method call করে, আসলে Adapter সেটা execute করে। UseCase এটা জানে না। Domain কখনো জানলো না database কীভাবে কাজ করলো। কাল যদি PostgreSQL বাদ দিয়ে MongoDB use করতে চাও — শুধু এই Adapter বদলাও। বাকি কিছু touch করতে হবে না।

🗺️ Mapper — The Translator (Most Overlooked!)
এটা অনেকেই miss করে কিন্তু এটা ছাড়া Clean Architecture চলে না। Mapper হলো conversion utility — Domain Entity ↔ JPA Entity ↔ DTO এই তিনটার মধ্যে translate করে। কারণ প্রতিটা layer-এ data-এর shape আলাদা। Controller যা receive করে সেটা DTO, UseCase যা নিয়ে কাজ করে সেটা Domain Entity, Database যা store করে সেটা JPA Entity। দুই ধরনের Mapper থাকে — একটা Application layer-এ যেটা DTO ↔ Domain convert করে, আরেকটা Infrastructure layer-এ যেটা Domain ↔ JPA Entity convert করে। Production-এ MapStruct library use করলে এই boilerplate automatically generate হয়।

6️ UseCase + ServiceImpl — The Brain
UseCase define করে application কী কী কাজ করতে পারে — এটা একটা interface। CreateUser, PlaceOrder, CancelBooking — application-এর সব capability এখানে listed থাকে। Controller শুধু এই interface জানে। ServiceImpl হলো সেই interface-এর actual implementation — এখানেই real business logic থাকে। এখানে:

→Duplicate check হয়
→Business rules apply হয়
→DTO থেকে Domain Entity বানানো হয় Mapper দিয়ে
→Port call করে data save বা fetch করা হয়
→Domain Entity থেকে ResponseDTO বানানো হয় Mapper দিয়ে Exception throw হয়

সবচেয়ে গুরুত্বপূর্ণ কথা: ServiceImpl-এ UserRepositoryPort inject হয় — UserJpaRepository বা UserRepositoryAdapter না। Service জানে না database কী, JPA কী। শুধু Port-এর method call করে। এটাই loose coupling।

7️ Controller — The Doorman
Controller হলো outermost layer। HTTP world এবং application-এর মধ্যে bridge। এর কাজ মাত্র চারটা — request receive করা, input validate করা, UseCase call করা, response পাঠানো। Controller-এ একটুও business logic নেই। কোনো if-else নেই business decision এর জন্য, কোনো database call নেই, কোনো transformation logic নেই। আর Controller-এ UserUseCase interface inject হয় — UserService directly না। কারণ Controller জানার দরকার নেই implementation কে করছে। কাল অন্য implementation দিলেও Controller-এ কোনো change নেই।

🔄 Full Request Flow — Ek Request এলে কী হয়?
ধরো "User Create" করার request এলো — HTTP POST আসলো → Controller request receive করলো → @Valid দিয়ে input validate হলো → UseCase-এর createUser() call হলো → ServiceImpl duplicate email check করলো Port দিয়ে → DTO থেকে Domain Entity বানালো Mapper দিয়ে → Password encode করলো → Business validation run করলো → Port-এর save() call করলো → Adapter সেটা receive করলো → Domain Entity থেকে JPA Entity বানালো EntityMapper দিয়ে → JpaRepository দিয়ে DB-তে save হলো → Saved JPA Entity আবার Domain Entity-তে convert হলো → Service-এ ফিরে এলো → Domain Entity থেকে ResponseDTO বানালো Mapper দিয়ে → Controller-এ ফিরে এলো → HTTP 201 Created response গেলো। পুরো journey-তে Domain কখনো জানলো না DB কীভাবে কাজ করলো। Controller কখনো জানলো না business logic কী। সবাই শুধু নিজের কাজ করলো।


#CleanArchitecture #SoftwareArchitecture #SpringBoot #JavaDeveloper #BackendDevelopment #ScalableSystems #CodeQuality #DesignPatterns #Microservices #SystemDesign #DevelopersLife #Programming #TechBangla #LearnProgramming #SoftwareEngineering



