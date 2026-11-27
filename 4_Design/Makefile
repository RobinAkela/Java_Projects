# Projekt 4: "make" plockar ut och kompilerar Java-filerna och gör PDF:en.
# "make run" kör testprogrammen, "make fail" visar de förbjudna anropen.
JAVA = Uppgift1-Composite/Component.java Uppgift1-Composite/Leaf.java \
       Uppgift1-Composite/Composite.java Uppgift1-Composite/Client.java \
       Uppgift2-Human/human/Human.java Uppgift2-Human/HumanTest.java \
       Uppgift2-Human/HumanTestFail.java

all: $(JAVA) design.pdf
	cd Uppgift1-Composite && javac Client.java
	cd Uppgift2-Human && javac HumanTest.java

$(JAVA): design.nw
	mkdir -p $(dir $@)
	notangle -R$@ design.nw > $@

design.pdf: design.nw
	noweave -n -delay design.nw > design.tex
	pdflatex -halt-on-error design.tex

run: all
	cd Uppgift1-Composite && java Client
	cd Uppgift2-Human && java HumanTest

fail: $(JAVA)
	-cd Uppgift2-Human && javac HumanTestFail.java
