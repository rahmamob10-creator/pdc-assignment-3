package assignment3;

import mpi.*;

public class PingPong {
    public static void main(String[] args) throws Exception {
        MPI.Init(args);
        int rank = MPI.COMM_WORLD.Rank();
        int size = MPI.COMM_WORLD.Size();

        if (size != 2) {
            if (rank == 0) {
                System.out.println("Error: Please run PingPong with exactly 2 processes.");
            }
            MPI.Finalize();
            return;
        }

        int[] counter = new int[1];
        counter[0] = 0;
        int threshold = 10;
        int tag = 99;

        while (counter[0] < threshold) {
            if (rank == 0) {
                MPI.COMM_WORLD.Send(counter, 0, 1, MPI.INT, 1, tag);
                System.out.println("Process 0 sent counter: " + counter[0]);

                MPI.COMM_WORLD.Recv(counter, 0, 1, MPI.INT, 1, tag);
                System.out.println("Process 0 received updated counter: " + counter[0]);
            } else if (rank == 1) {
                MPI.COMM_WORLD.Recv(counter, 0, 1, MPI.INT, 0, tag);
                counter[0] = counter[0] + 1;
                System.out.println("Process 1 incremented counter to: " + counter[0] + " and sending back...");
                MPI.COMM_WORLD.Send(counter, 0, 1, MPI.INT, 0, tag);
            }
        }

        if (rank == 0) {
            System.out.println("Threshold of 10 reached. Both processes terminating cleanly.");
        }

        MPI.Finalize();
    }
}