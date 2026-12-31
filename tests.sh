#!/usr/bin/env bash
set -e
mkdir -p unit/out
tc/jdk/bin/javac -cp tc/sdk/platforms/android-34/android.jar -d stub stub/*.java
tc/jdk/bin/javac -d unit/out unit/android/app/Activity.java stub/Core.java unit/{MainActivity,Work,Api,Test}.java Flow.java TimerState.java
set -e
G=tc/jars/gson-2.10.jar
tc/jdk/bin/javac -cp "$G":stub -d unit/out SearchData.java Team.java Knowledge.java Blueprint.java Topic.java TimerState.java unit/TimerTest.java Research.java unit/ResearchTest.java WebIndex.java PageReader.java MobileWeb.java unit/MobileTest.java unit/Engine402Test.java ModelBatch.java unit/BatchTest.java unit/VoiceTest.java unit/TopicTest.java Tavily.java unit/TavilyTest.java unit/SearchTest.java unit/GuideTest.java unit/PlanTest.java
for c in MobileTest Engine402Test TimerTest ResearchTest BatchTest VoiceTest TopicTest TavilyTest SearchTest GuideTest PlanTest;do tc/jdk/bin/java -ea -cp stub:unit/out:$G sk.jakub.cerber3d.$c; done
tc/jdk/bin/java -cp unit/out sk.jakub.cerber3d.Test
tc/jdk/bin/java -cp stub Check
