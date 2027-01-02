package roomescape.reservation;

import java.util.List;
import org.springframework.stereotype.Service;
import roomescape.member.LoginMember;
import roomescape.member.MemberDao;

@Service
public class ReservationService {
    private ReservationDao reservationDao;
    private MemberDao memberDao;

    public ReservationService(ReservationDao reservationDao, MemberDao memberDao) {
        this.reservationDao = reservationDao;
        this.memberDao = memberDao;
    }

    public ReservationResponse save(ReservationRequest reservationRequest, LoginMember loginMember) {
        String name = findReserverName(reservationRequest.getName(), loginMember);
        Reservation reservation = reservationDao.save(name, reservationRequest);

        return new ReservationResponse(reservation.getId(), name, reservation.getTheme().getName(), reservation.getDate(), reservation.getTime().getValue());
    }

    public void deleteById(Long id) {
        reservationDao.deleteById(id);
    }

    public List<ReservationResponse> findAll() {
        return reservationDao.findAll().stream()
                .map(it -> new ReservationResponse(it.getId(), it.getName(), it.getTheme().getName(), it.getDate(), it.getTime().getValue()))
                .toList();
    }

    private String findReserverName(String name, LoginMember loginMember) {
        if (name == null) {
            return loginMember.name();
        }
        return memberDao.findByName(name).getName();
    }
}
