package assignment3;

import mpi.*;
import java.util.Arrays;

public class ScatterGatherDouble {
    public static void main(String[] args) throws Exception {
        MPI.Init(args);
        int rank = MPI.COMM_WORLD.Rank();
        int size = MPI.COMM_WORLD.Size();
        int unitSize = 4;
        int root = 0;

        if (size != 4) {
            if (rank == 0) {
                System.out.println("Error: Please run ScatterGatherDouble with exactly 4 processes.");
            }
            MPI.Finalize();
            return;
        }

        int[] sendBuf = new int[size * unitSize];
        int[] recvBuf = new int[unitSize];
        int[] finalBuf = new int[size * unitSize];

        if (rank == root) {
            for (int i = 0; i < sendBuf.length; i++) {
                sendBuf[i] = i + 1;
            }
            System.out.println("Root (Rank 0) initial dataset: " + Arrays.toString(sendBuf));
        }

        MPI.COMM_WORLD.Scatter(sendBuf, 0, unitSize, MPI.INT,
                               recvBuf, 0, unitSize, MPI.INT, root);

        for (int i = 0; i < unitSize; i++) {
            recvBuf[i] = recvBuf[i] * 2;
        }
        System.out.println("Process " + rank + " local doubled values: " + Arrays.toString(recvBuf));

        MPI.COMM_WORLD.Gather(recvBuf, 0, unitSize, MPI.INT,
                              finalBuf, 0, unitSize, MPI.INT, root);

        if (rank == root) {
            System.out.println("Root (Rank 0) gathered final doubled dataset: " + Arrays.toString(finalBuf));
        }

        MPI.Finalize();
    }
}