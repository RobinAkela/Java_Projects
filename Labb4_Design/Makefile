# Labb 4: "make" plockar ut och kompilerar Java-filerna och gör PDF:en.
# "make run" kör testprogrammen, "make fail" visar de förbjudna anropen.
JAVA = Uppgift1-Composite/Component.java Uppgift1-Composite/Leaf.java \
       Uppgift1-Composite/Composite.java Uppgift1-Composite/Client.java \
       Uppgift2-Human/human/Human.java Uppgift2-Human/HumanTest.java \
       Uppgift2-Human/HumanTestFail.java

all: $(JAVA) labb4.pdf
	cd Uppgift1-Composite && javac Client.java
	cd Uppgift2-Human && javac HumanTest.java

$(JAVA): labb4.nw
	mkdir -p $(dir $@)
	notangle -R$@ labb4.nw > $@

labb4.pdf: labb4.nw
	noweave -n -delay labb4.nw > labb4.tex
	pdflatex -halt-on-error labb4.tex

run: all
	cd Uppgift1-Composite && java Client
	cd Uppgift2-Human && java HumanTest

fail: $(JAVA)
	-cd Uppgift2-Human && javac HumanTestFail.java
