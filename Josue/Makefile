JAVAC=javac
JAVA=java
CP=.;lib/openpdf-1.3.30.jar
MAIN=Main

SRC=$(wildcard *.java)
CLASSES=$(SRC:.java=.class)

all: $(CLASSES)

%.class: %.java
	$(JAVAC) -cp $(CP) $<

run: all
	$(JAVA) -cp $(CP) $(MAIN)

clean:
	del /Q *.class