import matplotlib.pyplot as plt

def draw_curve(ax, XX, YY):
  """
  The two lists XX and YY contain the x and y coordinates of the vertices
  of the line to plot (they must contain numbers and have equal lengths).
  Draw the line in blue (color code "b") and, if the curve is short enough,
  mark the vertices with dots in cyan (color code "c").
  """
  ax.plot(XX,YY, linewidth=2, color="b")
  if len(XX)<200: ax.plot(XX,YY,".",color="c")
  ax.grid(True)

def read_file(name):
  F = open(name, "r")
  XX, YY = list(), list()
  for L in F:
    x,y = [float(n) for n in L.split()]
    XX.append(x)
    YY.append(y)
  return XX, YY

if __name__=="__main__":
  import sys
  if len(sys.argv)!=2:
    print("Missing input file name")
    sys.exit(1)
  try:
    print("Read points from file", sys.argv[1])
    XP, YP = read_file(sys.argv[1])
    print("Plot",len(XP),"points")
    fig, ax = plt.subplots()
    draw_curve(ax, XP, YP)
    plt.show()
  except Exception as e:
    print("Errore",e)
