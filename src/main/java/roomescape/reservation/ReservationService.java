package roomescape.reservation;

import java.util.List;
import org.springframework.stereotype.Service;
import roomescape.auth.LoginMember;
import roomescape.member.MemberDao;

@Service
public class ReservationService {
    private final ReservationDao reservationDao;
    private final MemberDao memberDao;

    public ReservationService(ReservationDao reservationDao, MemberDao memberDao) {
        this.reservationDao = reservationDao;
        this.memberDao = memberDao;
    }

    public ReservationResponse save(ReservationRequest reservationRequest, LoginMember loginMember) {
        String name = loginMember.getName();
        if (reservationRequest.getName() != null) {
            name = memberDao.findByName(reservationRequest.getName()).getName();
        }
        ReservationRequest newReservationRequest = new ReservationRequest(name
                , reservationRequest.getDate(), reservationRequest.getTheme()
                , reservationRequest.getTime());
        Reservation reservation = reservationDao.save(newReservationRequest);

        return new ReservationResponse(reservation.getId(), newReservationRequest.getName(),
                reservation.getTheme().getName(), reservation.getDate(), reservation.getTime().getValue());
    }

    public void deleteById(Long id) {
        reservationDao.deleteById(id);
    }

    public List<ReservationResponse> findAll() {
        return reservationDao.findAll().stream()
                .map(it -> new ReservationResponse(it.getId(), it.getName(), it.getTheme().getName(), it.getDate(),
                        it.getTime().getValue()))
                .toList();
    }
}
